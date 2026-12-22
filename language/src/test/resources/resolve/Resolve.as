namespace /*decl:geo*/geo
{
    class /*decl:Point*/Point
    {
        float /*decl:x*/x;

        float /*decl:Length*/Length
        {
            get const { return /*ref:x*/x; }
            set { /*ref:x*/x = /*ref:Length*/value; }
        }

        Point(float x) {}

        float /*decl:Dot*/Dot(const /*ref:Point*/Point &in other) const
        {
            return /*ref:x*/x * other./*ref:x*/x;
        }
    }

    enum /*decl:Axis*/Axis { /*decl:X*/X, Y }
}

class /*decl:Base*/Base
{
    void /*decl:Hello*/Hello() {}
}

class Derived : /*ref:Base*/Base
{
    void Call()
    {
        /*ref:Hello*/Hello();
        this./*ref:Hello*/Hello();
    }
}

funcdef int /*decl:Callback*/Callback(int);

int /*decl:Apply*/Apply(/*ref:Callback*/Callback@ callback)
{
    return callback(1);
}

void Main(int /*decl:param*/param)
{
    /*ref:geo*/geo::/*ref:Point*/Point point(1);
    float length = point./*ref:Length*/Length;
    point./*ref:Dot*/Dot(point);

    int /*decl:local*/local = /*ref:param*/param;
    /*ref:local*/local++;
    string text = f"{/*ref:local*/local :03d} and {/*ref:param*/param > 0 ? "yes" : "no"}";

    geo::/*ref:Axis*/Axis a = geo::/*ref:X*/X;
    geo::Axis b = geo::Axis::/*ref:X*/X;
    /*ref:Apply*/Apply(null);

    auto made = geo::Point(2);
    made./*ref:x*/x = 3;

    for (int /*decl:i*/i = 0; /*ref:i*/i < 3; /*ref:i*/i++) {}
    /*ref:none*/Unknown();
}

class TArrayIterator<class T>
{
    T& Proceed() {}
}

class TArray<class T>
{
    TArrayIterator<T> Iterator() {}
}

class FEffect
{
    int /*decl:Id*/Id;
}

void Effects(TArray<FEffect> Effects)
{
    for (const FEffect& Effect : Effects)
        Effect./*ref:Id*/Id++;
    for (auto Effect : Effects)
        Effect./*ref:Id*/Id++;
}
