#version 150
uniform sampler2D DiffuseSampler;
uniform float Sensor;
uniform float Noise;
uniform float Time;
in vec2 texCoord;
out vec4 fragColor;

float hash(vec2 p) {
    vec3 q = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973));
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}
void main() {
    vec2 uv = texCoord;
    float phase = floor(Time * 450.0);
    float line = hash(vec2(floor(uv.y * 170.0), phase));
    uv.x += step(0.85,line) * (line - 0.92) * Noise;
    vec3 rgb = texture(DiffuseSampler, uv).rgb;
    float luma = dot(rgb, vec3(0.299,0.587,0.114));
    float grain = hash(gl_FragCoord.xy + phase) - 0.5;
    if (Sensor > 1.5) {
        bool hot = rgb.r > 0.22 && rgb.g < 0.08 * rgb.r && abs(rgb.b - 0.906 * rgb.r) < 0.025;
        rgb = hot ? vec3(1.0,0.99,0.94) * (0.77 + 0.23 * rgb.r) : vec3(0.045,0.06,0.085) + vec3(0.52,0.55,0.59) * pow(luma,0.72);
    } else if (Sensor > 0.5) {
        float gain = 1.0-exp(-max(luma-0.018,0.0)*3.65);
        rgb = vec3(0.02,0.07,0.044) + vec3(0.46,1.0,0.65)*gain + grain*0.06;
    } else {
        rgb = mix(rgb, vec3(luma), 0.15) * vec3(1.04,1.02,0.97);
    }
    vec2 delta = texCoord*2.0-1.0;
    rgb *= 1.0-0.36*smoothstep(0.29,1.85,dot(delta,delta));
    rgb *= 0.986+0.014*cos(gl_FragCoord.y*2.09);
    rgb += grain*(0.028+Noise*0.55) + (line-0.5)*Noise*0.25;
    fragColor = vec4(rgb,1.0);
}
