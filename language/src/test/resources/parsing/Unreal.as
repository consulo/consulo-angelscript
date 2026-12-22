// The syntax of Hazelight's Angelscript for Unreal Engine.
delegate void FOnScoreChanged(int NewScore);
event void FOnGameOver();

UENUM()
enum ETeam
{
    Red UMETA(DisplayName = "Red Team"),
    Blue
}

USTRUCT()
struct FScoreEntry
{
    UPROPERTY()
    FString PlayerName;

    int Score = 0;
}

UCLASS(Abstract, meta = (DisplayName = "Scoring Actor"))
class AScoringActor : AActor
{
    access Internal = private, UScoreBoard (readonly), * (editdefaults);

    UPROPERTY(DefaultComponent, RootComponent)
    USceneComponent Root;

    UPROPERTY(EditAnywhere, Category = "Scoring")
    access:Internal
    int Points = 10;

    default Root.RelativeLocation = FVector(0.0, 0.0, 100.0);
    default bReplicates = true;

    UFUNCTION(BlueprintOverride)
    void BeginPlay()
    {
        TArray<int> Values;
        for (int Value : Values)
            Print(f"Value {Value}");
        for (const int& Value : Values)
            Print(f"Value {Value}");
        for (auto Value : Values)
            Print(f"Value {Value}");
        Log(f"Town map: {CurrentTown.IsEmpty() ? "(world)" : CurrentTown} -> {Points :03d} {Points =}");

        TMap<FName, int> Scores;
        AActor Owner = Cast<AActor>(GetOwner());
        int& Entry = Scores.FindOrAdd(n"Player");
        Entry += Points;
    }
}

mixin void AddPoints(AScoringActor Self, int Amount)
{
    Self.Points += Amount;
}
