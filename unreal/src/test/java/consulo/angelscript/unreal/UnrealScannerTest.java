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
package consulo.angelscript.unreal;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What the scanners read from reflected C++ and from binds, as the provider writes it out.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class UnrealScannerTest {
    @Test
    public void testClass() {
        assertEntries(UnrealHeaderScanner.scan("""
                #include "Door.generated.h"

                UCLASS(BlueprintType, meta = (DisplayName = "Door"))
                class GAME_API ADoor : public AActor, public IInteractable
                {
                    GENERATED_BODY()
                public:
                    UPROPERTY(EditAnywhere, Category = "Door")
                    float OpenAngle = 90.0f;

                    UPROPERTY()
                    uint8 bLocked : 1;

                    UPROPERTY()
                    TArray<TObjectPtr<AActor>> Keys;

                #if WITH_EDITOR
                    void EditorOnly();
                #endif

                    UFUNCTION(BlueprintCallable, meta = (ScriptName = "Open"))
                    void K2_Open(const FVector& From, AActor* Opener = nullptr);

                    UFUNCTION(BlueprintPure)
                    FBox const& GetBounds() const;

                    UFUNCTION(BlueprintImplementableEvent)
                    void ReceiveOpened(int32 Times);

                    UFUNCTION(BlueprintCallable, meta = (NotInAngelscript))
                    void Hidden();

                    void NotReflected();
                };
                """),
            "ADoor TYPE class ADoor : AActor",
            "ADoor MEMBER float32 OpenAngle;",
            "ADoor MEMBER bool bLocked;",
            "ADoor MEMBER TArray<AActor> Keys;",
            "ADoor MEMBER void Open(const FVector& From, AActor Opener);",
            "ADoor MEMBER const FBox& GetBounds() const;",
            "ADoor MEMBER const FBox& get_Bounds() const;",
            "ADoor MEMBER void Opened(int32 Times);");
    }

    @Test
    public void testLibraries() {
        assertEntries(UnrealHeaderScanner.scan("""
                UCLASS()
                class UKismetDoorLibrary : public UBlueprintFunctionLibrary
                {
                    GENERATED_BODY()
                    UFUNCTION(BlueprintCallable, meta = (WorldContext = "WorldContextObject"))
                    static ENGINE_API ADoor* FindDoor(const UObject* WorldContextObject, FName Tag);
                };

                UCLASS(Meta = (ScriptMixin = "ADoor"))
                class UDoorMixinLibrary : public UObject
                {
                    GENERATED_BODY()
                    UFUNCTION(ScriptCallable)
                    static void Slam(ADoor* Door, float Force);
                };

                UENUM(BlueprintType)
                enum class EDoorState : uint8
                {
                    Closed,
                    Open = 2,
                    Max UMETA(Hidden)
                };
                """),
            "ADoor MEMBER void Slam(float32 Force);",
            "Door NAMESPACE_MEMBER ADoor FindDoor(FName Tag);",
            "EDoorState GLOBAL enum EDoorState { Closed, Open = 2 }",
            "UKismetDoorLibrary TYPE class UKismetDoorLibrary : UBlueprintFunctionLibrary");
    }

    @Test
    public void testBinds() {
        assertEntries(AngelscriptBindScanner.scan("""
                AS_FORCE_LINK const FAngelscriptBinds::FBind Bind_FDoorKey(FAngelscriptBinds::EOrder::Early, []
                {
                    auto FDoorKey_ = FAngelscriptBinds::ValueClass<FDoorKey>("FDoorKey", Flags);
                    FDoorKey_.Property("int32 Code", &FDoorKey::Code);
                    FDoorKey_.Method("bool Fits(const ADoor& Door) const no_discard", METHOD_TRIVIAL(FDoorKey, Fits));
                    FDoorKey_.Method("void Copy(int __any_implicit_integer Times, "
                                     "bool bLoud = false)", METHOD_TRIVIAL(FDoorKey, Copy));

                    auto Door_ = FAngelscriptBinds::ExistingClass("ADoor");
                    Door_.Method("void Knock()", METHOD_TRIVIAL(ADoor, Knock));
                    {
                        FAngelscriptBinds::FNamespace ns("Doors");
                        FAngelscriptBinds::BindGlobalFunction("int32 Count()", &CountDoors);
                    }
                    FAngelscriptBinds::BindGlobalFunction("void OpenAllDoors()", &OpenAll);
                });
                """),
            "ADoor MEMBER void Knock();",
            "Doors NAMESPACE_MEMBER int32 Count();",
            "FDoorKey TYPE class FDoorKey",
            "FDoorKey MEMBER int32 Code;",
            "FDoorKey MEMBER bool Fits(const ADoor& Door) const;",
            "FDoorKey MEMBER void Copy(int Times, bool bLoud = false);",
            "OpenAllDoors GLOBAL void OpenAllDoors();");
    }

    @Test
    public void testTemplateBindsAndComputedNamespaces() {
        assertEntries(AngelscriptBindScanner.scan("""
                AS_FORCE_LINK const FAngelscriptBinds::FBind Bind_FMath([]
                {
                    FAngelscriptBinds::FNamespace ns(
                        (UAngelscriptSettings::Get().MathNamespace == EAngelscriptMathNamespace::Math)
                        ? "Math": "FMath"
                    );
                    FAngelscriptBinds::BindGlobalFunction("float64 Max(float64 A, float64 B) no_discard", &Max);
                });
                AS_FORCE_LINK const FAngelscriptBinds::FBind Bind_TArray([]
                {
                    auto TArray_ = FAngelscriptBinds::ValueClass<FScriptArray>("TArray<class T>", Flags);
                    TArray_.Method("void Add(const T&in Value)", FUNC_NOJIT(FArrayOperations::Add));
                    {
                        FAngelscriptBinds::FNamespace ns(ClassName);
                        FAngelscriptBinds::BindGlobalFunction("void StaticClass()", &StaticClass);
                    }
                });
                """),
            "Math NAMESPACE_MEMBER float64 Max(float64 A, float64 B);",
            "TArray TYPE class TArray<class T>",
            "TArray MEMBER void Add(const T&in Value);");
    }

    @Test
    public void testAccessorsAndNamespaceEnums() {
        assertEntries(UnrealHeaderScanner.scan("""
                UENUM(BlueprintType)
                namespace ECollisionEnabled
                {
                    enum Type : int
                    {
                        NoCollision UMETA(DisplayName="No Collision"),
                        QueryOnly,
                    };
                }

                UCLASS()
                class ENGINE_API UPrimitiveComponent : public USceneComponent
                {
                    GENERATED_BODY()
                    UFUNCTION(BlueprintCallable, Category="Collision")
                    virtual void SetCollisionEnabled(ECollisionEnabled::Type NewType);

                    UFUNCTION(BlueprintPure, Category="Collision")
                    virtual ECollisionEnabled::Type GetCollisionEnabled() const;

                    UFUNCTION(BlueprintCallable)
                    void SetupAttachment(USceneComponent* Parent, FName Socket);
                };
                """),
            "ECollisionEnabled GLOBAL enum ECollisionEnabled { NoCollision, QueryOnly }",
            "UPrimitiveComponent TYPE class UPrimitiveComponent : USceneComponent",
            "UPrimitiveComponent MEMBER void SetCollisionEnabled(ECollisionEnabled NewType);",
            "UPrimitiveComponent MEMBER void set_CollisionEnabled(ECollisionEnabled NewType);",
            "UPrimitiveComponent MEMBER ECollisionEnabled GetCollisionEnabled() const;",
            "UPrimitiveComponent MEMBER ECollisionEnabled get_CollisionEnabled() const;",
            "UPrimitiveComponent MEMBER void SetupAttachment(USceneComponent Parent, FName Socket);");
    }

    @Test
    public void testSubsystems() {
        assertEntries(UnrealHeaderScanner.scan("""
                UCLASS()
                class MMONET_API UMmoWorldSubsystem : public UGameInstanceSubsystem
                {
                    GENERATED_BODY()
                };

                UCLASS()
                class UInputSubsystem : public ULocalPlayerSubsystem
                {
                    GENERATED_BODY()
                };
                """),
            "UInputSubsystem TYPE class UInputSubsystem : ULocalPlayerSubsystem",
            "UInputSubsystem NAMESPACE_MEMBER UInputSubsystem Get(ULocalPlayer LocalPlayer);",
            "UInputSubsystem NAMESPACE_MEMBER UInputSubsystem Get(APlayerController LocalPlayer);",
            "UMmoWorldSubsystem TYPE class UMmoWorldSubsystem : UGameInstanceSubsystem",
            "UMmoWorldSubsystem NAMESPACE_MEMBER UMmoWorldSubsystem Get();");
    }

    @Test
    public void testStaticNamespaces() {
        assertEntries(UnrealHeaderScanner.scan("""
                UCLASS(meta=(BlueprintThreadSafe, ScriptName="StringLibrary"), MinimalAPI)
                class UKismetStringLibrary : public UBlueprintFunctionLibrary
                {
                    UFUNCTION(BlueprintPure, meta = (BlueprintAutocast))
                    static ENGINE_API double Conv_StringToDouble(const FString& InString);
                };

                UCLASS(config=GameUserSettings, MinimalAPI)
                class UGameUserSettings : public UObject
                {
                    UFUNCTION(BlueprintCallable, Category=Settings)
                    static ENGINE_API UGameUserSettings* GetGameUserSettings();
                };
                """),
            "String NAMESPACE_MEMBER float64 Conv_StringToDouble(const FString& InString);",
            "UGameUserSettings TYPE class UGameUserSettings : UObject",
            "UGameUserSettings NAMESPACE_MEMBER UGameUserSettings GetGameUserSettings();",
            "UKismetStringLibrary TYPE class UKismetStringLibrary : UBlueprintFunctionLibrary");
    }

    @Test
    public void testNamespaces() {
        assertEquals("System", UnrealScriptNames.namespaceOf("UKismetSystemLibrary"));
        assertEquals("Gameplay", UnrealScriptNames.namespaceOf("UGameplayStatics"));
        assertEquals("Widget", UnrealScriptNames.namespaceOf("UWidgetBlueprintLibrary"));
        assertEquals("AIBlueprintHelper", UnrealScriptNames.namespaceOf("UAIBlueprintHelperLibrary"));
        assertEquals("UGameUserSettings", UnrealScriptNames.namespaceOf("UGameUserSettings"));
        assertEquals("ADoor", UnrealScriptNames.namespaceOf("ADoor"));
    }

    private static void assertEntries(Map<String, List<UnrealScriptEntry>> entries, String... expected) {
        List<String> actual = new ArrayList<>();
        for (Map.Entry<String, List<UnrealScriptEntry>> entry : new TreeMap<>(entries).entrySet()) {
            for (UnrealScriptEntry scriptEntry : entry.getValue()) {
                actual.add(entry.getKey() + " " + scriptEntry.kind() + " " + scriptEntry.text());
            }
        }
        assertEquals(List.of(expected), actual);
    }
}
