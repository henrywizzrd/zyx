import { useEffect, useRef } from "react";

const VERT = "attribute vec2 p;void main(){gl_Position=vec4(p,0.,1.);}";
const FRAG = `precision mediump float;
uniform vec2 res;uniform float t;uniform vec3 c0;uniform vec3 c1;uniform vec3 c2;uniform vec3 c3;
float h21(vec2 p){p=fract(p*vec2(123.34,456.21));p+=dot(p,p+45.32);return fract(p.x*p.y);}
float noise(vec2 p){vec2 i=floor(p);vec2 f=fract(p);vec2 u=f*f*(3.-2.*f);
return mix(mix(h21(i),h21(i+vec2(1.,0.)),u.x),mix(h21(i+vec2(0.,1.)),h21(i+vec2(1.,1.)),u.x),u.y);}
float fbm(vec2 p){float v=0.;float a=.5;for(int k=0;k<4;k++){v+=a*noise(p);p=p*2.02+vec2(1.7,9.2);a*=.5;}return v;}
void main(){vec2 p=gl_FragCoord.xy/res.y*2.2;
vec2 q=vec2(fbm(p+vec2(0.,t*.11)),fbm(p+vec2(5.2-t*.09,1.3-t*.09)));
vec2 r=vec2(fbm(p+3.6*q+vec2(1.7+t*.15,9.2+t*.15)),fbm(p+3.6*q+vec2(8.3-t*.13,2.8-t*.13)));
float f=fbm(p+3.2*r);
vec3 col=mix(c0,c1,smoothstep(.25,.75,f));
col=mix(col,c2,smoothstep(.35,.95,length(q))*.85);
col=mix(col,c3,smoothstep(.45,.85,r.y)*.75);
col*=.6+.65*f*f+.25*r.x;
gl_FragColor=vec4(clamp(col,0.,1.),1.);}`;

type RGB = [number, number, number];
const ACCENT: RGB = [0.42, 0.72, 0.72];
const BASE: RGB = [0.13, 0.28, 0.31];

/** The ZYX smoke (the vinyl theme's shader), drawn small and scaled up, about 30 times a second. */
export function Smoke({ accent = ACCENT, base = BASE }: { accent?: RGB; base?: RGB }) {
  const ref = useRef<HTMLCanvasElement>(null);
  useEffect(() => {
    const canvas = ref.current;
    const gl = canvas?.getContext("webgl", { antialias: false, alpha: false, powerPreference: "low-power" });
    if (!canvas || !gl) return;
    const shader = (type: number, src: string) => {
      const s = gl.createShader(type)!;
      gl.shaderSource(s, src);
      gl.compileShader(s);
      return s;
    };
    const prog = gl.createProgram()!;
    gl.attachShader(prog, shader(gl.VERTEX_SHADER, VERT));
    gl.attachShader(prog, shader(gl.FRAGMENT_SHADER, FRAG));
    gl.linkProgram(prog);
    if (!gl.getProgramParameter(prog, gl.LINK_STATUS)) return;
    gl.useProgram(prog);
    const buf = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, buf);
    gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 3, -1, -1, 3]), gl.STATIC_DRAW);
    const loc = gl.getAttribLocation(prog, "p");
    gl.enableVertexAttribArray(loc);
    gl.vertexAttribPointer(loc, 2, gl.FLOAT, false, 0, 0);
    const u = (n: string) => gl.getUniformLocation(prog, n);
    const mul = (c: RGB, k: number): RGB => [c[0] * k, c[1] * k, c[2] * k];
    gl.uniform3fv(u("c0"), mul(base, 0.55));
    gl.uniform3fv(u("c1"), mul(accent, 0.5));
    gl.uniform3fv(u("c2"), mul(accent, 0.92));
    gl.uniform3fv(u("c3"), mul(accent, 0.22));
    const ures = u("res"), ut = u("t");
    const size = () => {
      const r = canvas.getBoundingClientRect();
      const w = 360, h = Math.max(1, Math.round((w * r.height) / Math.max(1, r.width)));
      if (canvas.width !== w || canvas.height !== h) {
        canvas.width = w;
        canvas.height = h;
        gl.viewport(0, 0, w, h);
      }
      gl.uniform2f(ures, w, h);
    };
    size();
    const ob = new ResizeObserver(size);
    ob.observe(canvas);
    const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    let raf = 0, last = 0;
    const t0 = performance.now();
    const draw = (now: number) => {
      raf = requestAnimationFrame(draw);
      if (document.hidden || now - last < 33) return;
      last = now;
      gl.uniform1f(ut, 10 + (reduce ? 0 : (now - t0) / 4000));
      gl.drawArrays(gl.TRIANGLES, 0, 3);
    };
    raf = requestAnimationFrame(draw);
    return () => {
      cancelAnimationFrame(raf);
      ob.disconnect();
    };
  }, [accent, base]);
  return <canvas ref={ref} aria-hidden="true" style={{ position: "absolute", inset: 0, width: "100%", height: "100%", display: "block" }} />;
}
