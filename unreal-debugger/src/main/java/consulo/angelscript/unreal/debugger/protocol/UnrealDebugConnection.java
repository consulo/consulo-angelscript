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
package consulo.angelscript.unreal.debugger.protocol;

import consulo.logging.Logger;

import java.io.Closeable;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * A connection to the debug server of a running Unreal editor. Messages are read on a thread of the connection and
 * handed to the listener in their order; the server answers the requests in the order they came.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
public final class UnrealDebugConnection implements Closeable {
    public interface Listener {
        void messageReceived(UnrealDebugMessage message);

        void closed();
    }

    private static final Logger LOG = Logger.getInstance(UnrealDebugConnection.class);

    private static final int CONNECT_TIMEOUT_MILLIS = 5000;

    private final Socket mySocket;
    private final OutputStream myOutput;
    private volatile boolean myClosed;

    private UnrealDebugConnection(Socket socket) throws IOException {
        mySocket = socket;
        myOutput = socket.getOutputStream();
    }

    public static UnrealDebugConnection open(String host, int port, Listener listener) throws IOException {
        Socket socket = new Socket();
        try {
            socket.setTcpNoDelay(true);
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MILLIS);
        }
        catch (IOException e) {
            socket.close();
            throw e;
        }
        UnrealDebugConnection connection = new UnrealDebugConnection(socket);
        Thread reader = new Thread(() -> connection.read(listener), "Unreal Angelscript debugger " + host + ":" + port);
        reader.setDaemon(true);
        reader.start();
        return connection;
    }

    public boolean isClosed() {
        return myClosed;
    }

    public void send(UnrealDebugMessageType type) {
        send(new UnrealDebugMessageWriter(type));
    }

    public void send(UnrealDebugMessageWriter message) {
        if (myClosed) {
            return;
        }
        byte[] bytes = message.toBytes();
        try {
            synchronized (myOutput) {
                myOutput.write(bytes);
                myOutput.flush();
            }
        }
        catch (IOException e) {
            LOG.info(e);
            close();
        }
    }

    private void read(Listener listener) {
        try {
            DataInputStream input = new DataInputStream(mySocket.getInputStream());
            while (!myClosed) {
                // the server counts the payload only - unlike the length of what it reads, which counts the type too
                int length = readLength(input);
                if (length < 0) {
                    throw new IOException("Bad message length " + length);
                }
                int code = input.readUnsignedByte();
                byte[] payload = new byte[length];
                input.readFully(payload);
                UnrealDebugMessageType type = UnrealDebugMessageType.of(code);
                if (type != null) {
                    UnrealDebugMessage message = new UnrealDebugMessage(type, payload);
                    try {
                        listener.messageReceived(message);
                    }
                    catch (RuntimeException e) {
                        // a message of a server version this side does not know - the next one starts after it
                        LOG.error("Cannot read " + message, e);
                    }
                }
            }
        }
        catch (EOFException ignored) {
        }
        catch (IOException e) {
            if (!myClosed) {
                LOG.info(e);
            }
        }
        finally {
            close();
            listener.closed();
        }
    }

    private static int readLength(InputStream input) throws IOException {
        int b0 = input.read();
        int b1 = input.read();
        int b2 = input.read();
        int b3 = input.read();
        if ((b0 | b1 | b2 | b3) < 0) {
            throw new EOFException();
        }
        return b0 | (b1 << 8) | (b2 << 16) | (b3 << 24);
    }

    @Override
    public void close() {
        myClosed = true;
        try {
            mySocket.close();
        }
        catch (IOException ignored) {
        }
    }
}
