/*
 * Copyright 2013-2026 consulo.io
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package consulo.angelscript.unreal.debugger;

import consulo.angelscript.debugger.AngelScriptDebuggerEditorsProvider;
import consulo.angelscript.psi.resolve.UnrealScriptVisibilityProvider;
import consulo.angelscript.unreal.debugger.localize.UnrealDebuggerLocalize;
import consulo.angelscript.unreal.debugger.protocol.UnrealDebugConnection;
import consulo.angelscript.unreal.debugger.protocol.UnrealDebugMessage;
import consulo.angelscript.unreal.debugger.protocol.UnrealDebugMessageType;
import consulo.angelscript.unreal.debugger.protocol.UnrealDebugMessageWriter;
import consulo.application.Application;
import consulo.application.ReadAction;
import consulo.application.util.concurrent.AppExecutorUtil;
import consulo.execution.ExecutionResult;
import consulo.execution.debug.XDebugProcess;
import consulo.execution.debug.XDebugSession;
import consulo.execution.debug.XDebuggerUtil;
import consulo.execution.debug.XSourcePosition;
import consulo.execution.debug.breakpoint.XBreakpointHandler;
import consulo.execution.debug.breakpoint.XExpression;
import consulo.execution.debug.breakpoint.XLineBreakpoint;
import consulo.execution.debug.evaluation.XDebuggerEditorsProvider;
import consulo.execution.debug.frame.XSuspendContext;
import consulo.execution.ui.ExecutionConsole;
import consulo.module.content.ProjectRootManager;
import consulo.process.ProcessHandler;
import consulo.project.Project;
import consulo.process.ProcessOutputTypes;
import consulo.util.dataholder.Key;
import consulo.util.io.FileUtil;
import consulo.virtualFileSystem.LocalFileSystem;
import consulo.virtualFileSystem.VirtualFile;
import consulo.virtualFileSystem.util.VirtualFileUtil;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A session with the Angelscript debug server of a running Unreal editor - Hazelight's protocol, as their VS Code
 * extension speaks it. The engine runs the scripts, holds the breakpoints and stops; this side sends commands and
 * shows what it answers. The server answers requests in their order and does not number them, so a request is sent
 * together with the queueing of the future its answer completes.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
public class UnrealDebugProcess extends XDebugProcess {
    /**
     * The version of the protocol this side speaks: 1 adds the module names of the call stack, 2 the addresses of the
     * variables.
     */
    private static final int ADAPTER_VERSION = 2;

    private static final long EVALUATE_TIMEOUT_SECONDS = 10;

    private static final Key<Integer> BREAKPOINT_ID = Key.create("angelscript.unreal.breakpoint.id");

    private final String myHost;
    private final int myPort;
    private final ExecutionResult myExecutionResult;
    private final XBreakpointHandler<?>[] myBreakpointHandlers;

    private volatile @Nullable UnrealDebugConnection myConnection;
    private volatile int myServerVersion;

    private final AtomicInteger myNextBreakpointId = new AtomicInteger(1);
    private final Map<Integer, XLineBreakpoint<?>> myBreakpoints = new ConcurrentHashMap<>();
    /**
     * The line the server moved a breakpoint to, 1-based.
     */
    private final Map<Integer, Integer> myServerLines = new ConcurrentHashMap<>();

    private final Queue<CompletableFuture<UnrealDebugMessage>> myCallStackRequests = new ConcurrentLinkedQueue<>();
    private final Queue<CompletableFuture<UnrealDebugMessage>> myVariableRequests = new ConcurrentLinkedQueue<>();
    private final Queue<CompletableFuture<UnrealDebugMessage>> myEvaluateRequests = new ConcurrentLinkedQueue<>();

    public UnrealDebugProcess(XDebugSession session, ExecutionResult executionResult, String host, int port) {
        super(session);
        myExecutionResult = executionResult;
        myHost = host;
        myPort = port;
        myBreakpointHandlers = new XBreakpointHandler[]{new UnrealLineBreakpointHandler(this)};
    }

    @Override
    public XBreakpointHandler<?>[] getBreakpointHandlers() {
        return myBreakpointHandlers;
    }

    @Override
    public XDebuggerEditorsProvider getEditorsProvider() {
        return AngelScriptDebuggerEditorsProvider.INSTANCE;
    }

    @Override
    protected ProcessHandler doGetProcessHandler() {
        return myExecutionResult.getProcessHandler();
    }

    @Override
    public ExecutionConsole createConsole() {
        return myExecutionResult.getExecutionConsole();
    }

    @Override
    public void sessionInitialized() {
        Application.get().executeOnPooledThread(this::connect);
    }

    private void connect() {
        print(UnrealDebuggerLocalize.consoleConnecting(myHost, String.valueOf(myPort)).get() + "\n");
        UnrealDebugConnection connection;
        try {
            connection = UnrealDebugConnection.open(myHost, myPort, new UnrealDebugConnection.Listener() {
                @Override
                public void messageReceived(UnrealDebugMessage message) {
                    UnrealDebugProcess.this.messageReceived(message);
                }

                @Override
                public void closed() {
                    disconnected();
                }
            });
        }
        catch (IOException e) {
            print(UnrealDebuggerLocalize.consoleCannotConnect(myHost, String.valueOf(myPort), String.valueOf(e.getMessage())).get() + "\n");
            getProcessHandler().destroyProcess();
            return;
        }
        myConnection = connection;
        connection.send(new UnrealDebugMessageWriter(UnrealDebugMessageType.START_DEBUGGING).writeInt(ADAPTER_VERSION));
        connection.send(UnrealDebugMessageType.REQUEST_BREAK_FILTERS);
        for (VirtualFile file : breakpointFiles()) {
            sendBreakpoints(file);
        }
        print(UnrealDebuggerLocalize.consoleConnected().get() + "\n");
    }

    private void disconnected() {
        myConnection = null;
        failAll(myCallStackRequests);
        failAll(myVariableRequests);
        failAll(myEvaluateRequests);
        ProcessHandler processHandler = getProcessHandler();
        if (!processHandler.isProcessTerminated()) {
            print(UnrealDebuggerLocalize.consoleDisconnected().get() + "\n");
            processHandler.destroyProcess();
        }
    }

    private static void failAll(Queue<CompletableFuture<UnrealDebugMessage>> requests) {
        for (CompletableFuture<UnrealDebugMessage> request; (request = requests.poll()) != null; ) {
            request.completeExceptionally(new IOException("Disconnected"));
        }
    }

    private void messageReceived(UnrealDebugMessage message) {
        switch (message.getType()) {
            case DEBUG_SERVER_VERSION -> myServerVersion = message.readInt();
            case BREAK_FILTERS -> breakFiltersReceived(message);
            case SET_BREAKPOINT -> breakpointMoved(message);
            case HAS_STOPPED -> stopped(message);
            case HAS_CONTINUED -> continued();
            case CALL_STACK -> answer(myCallStackRequests, message);
            case VARIABLES -> answer(myVariableRequests, message);
            case EVALUATE -> answer(myEvaluateRequests, message);
            default -> {
            }
        }
    }

    private static void answer(Queue<CompletableFuture<UnrealDebugMessage>> requests, UnrealDebugMessage message) {
        CompletableFuture<UnrealDebugMessage> request = requests.poll();
        if (request != null) {
            request.complete(message);
        }
    }

    /**
     * The kinds of errors the engine can break on - all of them, as VS Code enables them by default.
     */
    private void breakFiltersReceived(UnrealDebugMessage message) {
        int count = message.readInt();
        UnrealDebugMessageWriter options = new UnrealDebugMessageWriter(UnrealDebugMessageType.BREAK_OPTIONS).writeInt(count);
        for (int i = 0; i < count; i++) {
            options.writeString(message.readString());
            // the title
            message.readString();
        }
        send(options);
    }

    private void stopped(UnrealDebugMessage message) {
        String reason = message.readString();
        // the description
        message.readString();
        String text = message.readString();
        if ("exception".equals(reason) && !text.isEmpty()) {
            getProcessHandler().notifyTextAvailable(text + "\n", ProcessOutputTypes.STDERR);
        }
        requestCallStack().whenCompleteAsync((entries, error) -> {
            if (error != null) {
                return;
            }
            UnrealSuspendContext context = ReadAction.compute(() -> new UnrealSuspendContext(this, entries));
            XLineBreakpoint<?> breakpoint = "breakpoint".equals(reason) ? findBreakpoint(entries) : null;
            if (breakpoint == null) {
                getSession().positionReached(context);
                return;
            }
            String condition = expressionText(breakpoint.getConditionExpression());
            if (condition != null) {
                UnrealVariable result = evaluateNow(condition);
                if (result != null && !"true".equalsIgnoreCase(result.value())) {
                    resume(context);
                    return;
                }
            }
            String logExpression = expressionText(breakpoint.getLogExpressionObject());
            String logged = null;
            if (logExpression != null) {
                UnrealVariable result = evaluateNow(logExpression);
                logged = result == null ? UnrealDebuggerLocalize.cannotEvaluate(logExpression).get() : result.value();
            }
            if (!getSession().breakpointReached(breakpoint, logged, context)) {
                resume(context);
            }
        }, AppExecutorUtil.getAppExecutorService());
    }

    private static @Nullable String expressionText(@Nullable XExpression expression) {
        String text = expression == null ? null : expression.getExpression().trim();
        return text == null || text.isEmpty() ? null : text;
    }

    /**
     * The engine evaluates in the top frame while it is stopped; the conditions and the log expressions of breakpoints are
     * evaluated by the debug process, before the session hears of the stop.
     */
    private @Nullable UnrealVariable evaluateNow(String expression) {
        try {
            return requestEvaluate(expression, 0).get(EVALUATE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
        catch (ExecutionException | TimeoutException e) {
            return null;
        }
    }

    private void continued() {
        if (getSession().isSuspended()) {
            getSession().sessionResumed();
        }
    }

    private @Nullable XLineBreakpoint<?> findBreakpoint(List<UnrealCallStackEntry> entries) {
        UnrealCallStackEntry top = entries.stream().filter(UnrealCallStackEntry::isScript).findFirst().orElse(null);
        if (top == null) {
            return null;
        }
        VirtualFile file = ReadAction.compute(() -> findFile(top));
        if (file == null) {
            return null;
        }
        for (Map.Entry<Integer, XLineBreakpoint<?>> entry : myBreakpoints.entrySet()) {
            XLineBreakpoint<?> breakpoint = entry.getValue();
            int line = myServerLines.getOrDefault(entry.getKey(), breakpoint.getLine() + 1);
            if (line == top.line() && file.equals(breakpoint.getFile())) {
                return breakpoint;
            }
        }
        return null;
    }

    // breakpoints

    void registerBreakpoint(XLineBreakpoint<?> breakpoint) {
        Integer id = breakpoint.getUserData(BREAKPOINT_ID);
        if (id == null) {
            id = myNextBreakpointId.getAndIncrement();
            breakpoint.putUserData(BREAKPOINT_ID, id);
        }
        myBreakpoints.put(id, breakpoint);
        myServerLines.remove(id);
        VirtualFile file = breakpoint.getFile();
        if (file != null) {
            sendBreakpoints(file);
        }
    }

    void unregisterBreakpoint(XLineBreakpoint<?> breakpoint) {
        Integer id = breakpoint.getUserData(BREAKPOINT_ID);
        if (id == null || myBreakpoints.remove(id) == null) {
            return;
        }
        myServerLines.remove(id);
        VirtualFile file = breakpoint.getFile();
        if (file != null) {
            sendBreakpoints(file);
        }
    }

    private Set<VirtualFile> breakpointFiles() {
        Set<VirtualFile> files = new LinkedHashSet<>();
        for (XLineBreakpoint<?> breakpoint : myBreakpoints.values()) {
            VirtualFile file = breakpoint.getFile();
            if (file != null) {
                files.add(file);
            }
        }
        return files;
    }

    /**
     * The server replaces the breakpoints of a file with those sent after the clear.
     */
    private void sendBreakpoints(VirtualFile file) {
        UnrealDebugConnection connection = myConnection;
        if (connection == null) {
            return;
        }
        String path = FileUtil.toSystemDependentName(file.getPath());
        String moduleName = moduleName(file);
        synchronized (connection) {
            connection.send(new UnrealDebugMessageWriter(UnrealDebugMessageType.CLEAR_BREAKPOINTS).writeString(path).writeString(moduleName));
            for (Map.Entry<Integer, XLineBreakpoint<?>> entry : myBreakpoints.entrySet()) {
                XLineBreakpoint<?> breakpoint = entry.getValue();
                if (file.equals(breakpoint.getFile())) {
                    connection.send(new UnrealDebugMessageWriter(UnrealDebugMessageType.SET_BREAKPOINT)
                        .writeString(path)
                        .writeInt(breakpoint.getLine() + 1)
                        .writeInt(entry.getKey())
                        .writeString(moduleName));
                    // the engine answers only a breakpoint it moves or rejects
                    getSession().setBreakpointVerified(breakpoint);
                }
            }
        }
    }

    /**
     * The server answers a breakpoint it put at another line - the next with code - or at none, -1: a line without code,
     * or one another breakpoint already moved to.
     */
    private void breakpointMoved(UnrealDebugMessage message) {
        // the file
        message.readString();
        int line = message.readInt();
        int id = message.readInt();
        XLineBreakpoint<?> breakpoint = myBreakpoints.get(id);
        if (breakpoint == null) {
            return;
        }
        if (line == -1) {
            myServerLines.remove(id);
            getSession().setBreakpointInvalid(breakpoint, UnrealDebuggerLocalize.breakpointNoCode().get());
        }
        else {
            myServerLines.put(id, line);
            getSession().setBreakpointVerified(breakpoint);
        }
    }

    /**
     * {@code Ships.Ship} of {@code Script/Ships/Ship.as}, under the {@code Script} directory of a project or a plugin.
     */
    static String moduleName(VirtualFile file) {
        VirtualFile root = UnrealScriptVisibilityProvider.findScriptRoot(file);
        String relative = root == null ? null : VirtualFileUtil.getRelativePath(file, root, '.');
        if (relative == null) {
            return "";
        }
        return relative.endsWith(".as") ? relative.substring(0, relative.length() - 3) : relative;
    }

    // requests

    private void send(UnrealDebugMessageWriter message) {
        UnrealDebugConnection connection = myConnection;
        if (connection != null) {
            connection.send(message);
        }
    }

    private CompletableFuture<UnrealDebugMessage> request(Queue<CompletableFuture<UnrealDebugMessage>> requests,
                                                          UnrealDebugMessageWriter message) {
        CompletableFuture<UnrealDebugMessage> future = new CompletableFuture<>();
        UnrealDebugConnection connection = myConnection;
        if (connection == null) {
            future.completeExceptionally(new IOException("Not connected"));
            return future;
        }
        synchronized (requests) {
            requests.add(future);
            connection.send(message);
        }
        return future;
    }

    CompletableFuture<List<UnrealCallStackEntry>> requestCallStack() {
        return request(myCallStackRequests, new UnrealDebugMessageWriter(UnrealDebugMessageType.REQUEST_CALL_STACK)).thenApply(message -> {
            int count = message.readInt();
            List<UnrealCallStackEntry> entries = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                String name = message.readString();
                String sourcePath = message.readString();
                int line = message.readInt();
                String moduleName = myServerVersion > 0 ? message.readString() : "";
                entries.add(new UnrealCallStackEntry(name, sourcePath, line, moduleName));
            }
            return entries;
        });
    }

    CompletableFuture<List<UnrealVariable>> requestVariables(String path) {
        UnrealDebugMessageWriter request = new UnrealDebugMessageWriter(UnrealDebugMessageType.REQUEST_VARIABLES).writeString(path);
        return request(myVariableRequests, request).thenApply(message -> {
            int count = message.readInt();
            List<UnrealVariable> variables = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                variables.add(UnrealVariable.read(message, path, myServerVersion));
            }
            return variables;
        });
    }

    /**
     * The value of {@code expression} in frame {@code frameIndex}; its members are under the path
     * {@code frameIndex:expression}. An empty value is an expression the server could not evaluate.
     */
    CompletableFuture<@Nullable UnrealVariable> requestEvaluate(String expression, int frameIndex) {
        UnrealDebugMessageWriter request = new UnrealDebugMessageWriter(UnrealDebugMessageType.REQUEST_EVALUATE)
            .writeString(expression)
            .writeInt(frameIndex);
        String path = expression.matches("^[0-9]+:.*") ? expression : frameIndex + ":" + expression;
        return request(myEvaluateRequests, request).thenApply(message -> {
            // the name
            message.readString();
            String value = message.readString();
            String type = message.readString();
            boolean hasMembers = message.readBool();
            return value.isEmpty() ? null : new UnrealVariable(path, expression, value, type, hasMembers);
        });
    }

    // files

    /**
     * The file of a frame: its path, when the scripts are on this machine, else its module under a script root of the
     * project - the editor can run on another machine, or from another checkout.
     */
    @Nullable VirtualFile findFile(UnrealCallStackEntry entry) {
        VirtualFile file = LocalFileSystem.getInstance().findFileByPath(FileUtil.toSystemIndependentName(entry.sourcePath()));
        if (file != null || entry.moduleName().isEmpty()) {
            return file;
        }
        String relative = entry.moduleName().replace('.', '/') + ".as";
        for (VirtualFile root : scriptRoots()) {
            VirtualFile candidate = root.findFileByRelativePath(relative);
            if (candidate != null) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * The {@code Script} directories of the project: of its content roots, of its base directory, of the files with
     * breakpoints.
     */
    private Set<VirtualFile> scriptRoots() {
        Set<VirtualFile> roots = new LinkedHashSet<>();
        Project project = getSession().getProject();
        List<VirtualFile> directories = new ArrayList<>(List.of(ProjectRootManager.getInstance(project).getContentRoots()));
        VirtualFile baseDir = project.getBaseDir();
        if (baseDir != null) {
            directories.add(baseDir);
        }
        for (VirtualFile directory : directories) {
            if (UnrealScriptVisibilityProvider.isScriptRoot(directory)) {
                roots.add(directory);
            }
            VirtualFile script = directory.findChild("Script");
            if (script != null && UnrealScriptVisibilityProvider.isScriptRoot(script)) {
                roots.add(script);
            }
        }
        for (VirtualFile file : breakpointFiles()) {
            VirtualFile root = UnrealScriptVisibilityProvider.findScriptRoot(file);
            if (root != null) {
                roots.add(root);
            }
        }
        return roots;
    }

    @Nullable XSourcePosition findPosition(UnrealCallStackEntry entry) {
        if (!entry.isScript()) {
            return null;
        }
        VirtualFile file = findFile(entry);
        return file == null ? null : XDebuggerUtil.getInstance().createPosition(file, Math.max(0, entry.line() - 1));
    }

    // commands

    @Override
    public void startPausing() {
        send(new UnrealDebugMessageWriter(UnrealDebugMessageType.PAUSE));
    }

    @Override
    public void resume(@Nullable XSuspendContext context) {
        send(new UnrealDebugMessageWriter(UnrealDebugMessageType.CONTINUE));
    }

    @Override
    public void startStepOver(@Nullable XSuspendContext context) {
        send(new UnrealDebugMessageWriter(UnrealDebugMessageType.STEP_OVER));
    }

    @Override
    public void startStepInto(@Nullable XSuspendContext context) {
        send(new UnrealDebugMessageWriter(UnrealDebugMessageType.STEP_IN));
    }

    @Override
    public void startStepOut(@Nullable XSuspendContext context) {
        send(new UnrealDebugMessageWriter(UnrealDebugMessageType.STEP_OUT));
    }

    @Override
    public void stop() {
        UnrealDebugConnection connection = myConnection;
        myConnection = null;
        if (connection != null) {
            connection.send(UnrealDebugMessageType.STOP_DEBUGGING);
            connection.send(UnrealDebugMessageType.DISCONNECT);
            connection.close();
        }
    }

    /**
     * Ends Play In Editor.
     */
    public void stopPlayInEditor() {
        send(new UnrealDebugMessageWriter(UnrealDebugMessageType.STOP_PIE));
    }

    private void print(String text) {
        getProcessHandler().notifyTextAvailable(text, ProcessOutputTypes.SYSTEM);
    }

    @Override
    public String toString() {
        return "UnrealDebugProcess[" + myHost + ":" + myPort + ", connected=" + Objects.nonNull(myConnection) + "]";
    }
}
