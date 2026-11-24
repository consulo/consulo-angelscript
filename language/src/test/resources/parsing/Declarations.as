#include "shared/geometry.as"

namespace game::util
{
    shared enum Color : uint8 { Red, Green = 2, Blue, }

    funcdef void Visitor(IShape@ shape, int &out count);

    typedef float real;
}

using namespace game::util;

import void External(int a) from "other";

[editable]
int g_Count = 0, g_Other;

const array<array<int>>@ g_Table;

interface IShape
{
    float Area() const;
    int Sides { get const; }
}

shared abstract class Circle : IShape, game::Base
{
    private float m_Radius = 1.5f;
    private Point m_Center(0, 0);

    Circle(float radius) { m_Radius = radius; }
    ~Circle() {}

    float Area() const override { return m_Radius ** 2; }

    float Radius
    {
        get const { return m_Radius; }
        set { m_Radius = value; }
    }

    int get() { return 0; }

    funcdef bool Filter(int);
}

mixin class Named { string name; }

Foo g_Object(1, 2);
void Prototype(int, float &in);
Foo Prototype2(a, b);

#if EDITOR
void EditorOnly() {}
#endif
