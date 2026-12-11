#version 120
// PAVOR - shader de terror: névoa densa, cores mortas, vinheta, granulação e tremor de luz

uniform sampler2D colortex0;
uniform sampler2D depthtex0;
uniform float near;
uniform float far;
uniform float frameTimeCounter;
uniform float rainStrength;
uniform ivec2 eyeBrightnessSmooth;

varying vec2 texcoord;

float linearDepth(float d) {
    return (2.0 * near * far) / (far + near - (2.0 * d - 1.0) * (far - near));
}

float rand(vec2 co) {
    return fract(sin(dot(co, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec3 color = texture2D(colortex0, texcoord).rgb;
    float depth = texture2D(depthtex0, texcoord).r;
    float dist = linearDepth(depth);

    // Cores mortas / dessaturadas
    float lum = dot(color, vec3(0.299, 0.587, 0.114));
    color = mix(vec3(lum), color, 0.30);

    // Contraste pesado e escurecimento geral
    color = pow(color, vec3(1.45)) * 0.75;

    // Tom frio e doentio
    color *= vec3(0.72, 0.88, 0.95);

    // Lugares escuros (cavernas, interiores) ficam ainda mais escuros
    float indoor = float(eyeBrightnessSmooth.y) / 240.0;
    color *= mix(0.55, 1.0, indoor);

    // Névoa densa e escura (mais forte na chuva)
    float density = 0.032 + rainStrength * 0.02;
    float fog = 1.0 - exp(-dist * density);
    vec3 fogColor = vec3(0.015, 0.022, 0.028);
    color = mix(color, fogColor, clamp(fog, 0.0, 1.0));

    // Tremor sutil de luz
    float flicker = 1.0 - 0.06 * (sin(frameTimeCounter * 9.0) * sin(frameTimeCounter * 2.3 + 1.7));
    color *= flicker;

    // Vinheta forte
    vec2 uv = texcoord - 0.5;
    float vig = smoothstep(0.85, 0.2, length(uv));
    color *= mix(0.35, 1.0, vig);

    // Granulação de filme
    float grain = (rand(texcoord * 1000.0 + frameTimeCounter) - 0.5) * 0.06;
    color += grain;

    /* DRAWBUFFERS:0 */
    gl_FragData[0] = vec4(max(color, 0.0), 1.0);
}
