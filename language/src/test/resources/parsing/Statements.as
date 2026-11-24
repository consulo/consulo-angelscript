void Main(const string &in text = "", int[] values = {})
{
    int a = 1, b;
    Foo@ h = null;
    array<int> arr = {1, 2, , 4};
    auto x = array<int>(3);
    a * b;
    a < b;
    h = @other;
    if (h !is null && !isValid) a++; else --a;
    for (int i = 0; i < 10; i++, a--) {}
    for (;;) break;
    foreach (int v, uint i : values) continue;
    while (a > 0) a >>= 1;
    do { a = a >> 2 >>> 1; } while (a > 0 and b < 1 or not a == 2);
    switch (a)
    {
        case 1:
        case 2: b = 3; break;
        default: return;
    }
    try { Throw(); } catch { print("caught"); }
    float f = float(a) + cast<Foo>(h).value;
    Call(name: "x", 2)[0].Base::Method();
    ::GlobalFunc(a ? b : c);
    funcPtr = function(a, int b) { return a + b; };
    string s = "a" "b" """heredoc""";
    x = y = z += 3 ** 2 ** 2;
    super(1);
    this.a = obj.b.c[1, 2];
    using namespace game;
#if EDITOR
    print("editor");
#endif
}
