#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;

uniform sampler2D Sampler2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 IViewRotMat;
uniform int FogShape;

out float vertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;

uniform vec2 ScreenSize;
uniform float GameTime;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    bool litwarpsPantallaCompleta = abs(Color.r - 0.00392) < 0.002 && abs(Color.g - 0.04314) < 0.002 && Color.a > 0.99;
    if (litwarpsPantallaCompleta) {
        int litwarpsEsquina = gl_VertexID % 4;
        vec2 litwarpsVertice = vec2(litwarpsEsquina >= 2 ? 1.0 : -1.0,
                (litwarpsEsquina == 1 || litwarpsEsquina == 2) ? -1.0 : 1.0);
        float litwarpsAspecto = floor(Color.b * 255.0 + 0.5) / 32.0;
        if (litwarpsAspecto > 0.0 && ScreenSize.y > 0.0) {
            float litwarpsPantalla = ScreenSize.x / ScreenSize.y;
            litwarpsVertice *= litwarpsPantalla > litwarpsAspecto
                    ? vec2(1.0, litwarpsPantalla / litwarpsAspecto)
                    : vec2(litwarpsAspecto / litwarpsPantalla, 1.0);
        }
        gl_Position = vec4(litwarpsVertice, -0.999, 1.0);
    } else if (GameTime < -0.52 && GameTime > -0.99
            && abs(ProjMat[2][3]) < 1.0e-6 && abs(ProjMat[3][3] - 1.0) < 1.0e-4
            && ProjMat[0][0] > 0.0 && ProjMat[1][1] < 0.0) {
        vec2 litwarpsGui = floor(vec2(2.0 / ProjMat[0][0], -2.0 / ProjMat[1][1]) + 0.5);
        vec2 litwarpsOrigen = floor((litwarpsGui - vec2(176.0, 222.0)) * 0.5 + 1.0e-3);
        vec2 litwarpsPosicion = (ModelViewMat * vec4(Position, 1.0)).xy;
        if (all(greaterThanEqual(litwarpsPosicion, litwarpsOrigen))
                && all(lessThanEqual(litwarpsPosicion, litwarpsOrigen + vec2(176.0, 222.0)))) {
            gl_Position = vec4(2.0, 2.0, 2.0, 1.0);
        }
    }

    vertexDistance = fog_distance(ModelViewMat, IViewRotMat * Position, FogShape);
    vertexColor = Color * texelFetch(Sampler2, UV2 / 16, 0);
    texCoord0 = UV0;
    if (litwarpsPantallaCompleta) {
        vertexColor = vec4(1.0);
        vertexDistance = 0.0;
    }
}
