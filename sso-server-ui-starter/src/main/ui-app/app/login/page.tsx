"use client";

import dynamic from "next/dynamic";
import Link from "next/link";
import { gsap } from "gsap";
import { useEffect, useRef, useState } from "react";

const HeroCanvas = dynamic(() => import("@/components/hero-canvas").then((mod) => mod.HeroCanvas), {
  ssr: false
});

export default function LoginPage() {
  const rootRef = useRef<HTMLDivElement>(null);
  const [status, setStatus] = useState({
    error: false,
    logout: false,
    registered: false
  });

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    setStatus({
      error: params.has("error"),
      logout: params.has("logout"),
      registered: params.has("registered")
    });

    const ctx = gsap.context(() => {
      gsap.fromTo(
        "[data-login-enter]",
        { opacity: 0, y: 28 },
        { opacity: 1, y: 0, duration: 0.95, stagger: 0.08, ease: "power3.out" }
      );
    }, rootRef);
    return () => ctx.revert();
  }, []);

  return (
    <main ref={rootRef} className="relative min-h-screen overflow-hidden px-6 py-8 lg:px-10">
      <div className="mx-auto grid min-h-[calc(100vh-4rem)] max-w-7xl gap-8 lg:grid-cols-[0.92fr_1.08fr]">
        <section className="panel relative rounded-[2rem] p-8 lg:p-10">
          <HeroCanvas />
          <div className="relative z-10 flex h-full flex-col justify-between">
            <div>
              <div data-login-enter className="eyebrow text-black/65">
                统一登录
              </div>
              <h1 data-login-enter className="display-copy mt-8 text-[3.6rem] leading-[0.9] text-ink lg:text-[5.2rem]">
                登录一次，贯穿整套系统。
              </h1>
            </div>
            <div data-login-enter className="max-w-md text-base leading-7 text-black/65">
              官方前端是可选层。你可以直接用、做品牌化，也可以完全替换，而不影响底层认证能力。
            </div>
          </div>
        </section>

        <section className="panel rounded-[2rem] p-8 lg:p-10">
          <div className="flex h-full flex-col">
            <div className="flex items-center justify-between">
              <span data-login-enter className="text-xs uppercase tracking-[0.28em] text-black/45">
                ZPC SSO
              </span>
              <Link data-login-enter href="/register" className="magnetic-link text-sm text-black/65">
                创建账号
              </Link>
            </div>

            <div className="mt-12 max-w-xl">
              <h2 data-login-enter className="text-4xl font-semibold tracking-tight text-ink">
                登录后继续。
              </h2>
              <p data-login-enter className="mt-4 text-base leading-7 text-black/65">
                表单直接提交给 Spring Security，因此 OAuth 授权跳转链路仍然可以完整保留。
              </p>
            </div>

            {(status.error || status.logout || status.registered) && (
              <div data-login-enter className="mt-8 rounded-[1.4rem] border border-black/10 bg-white/60 p-5 text-sm leading-7 text-black/75">
                {status.error && <div>登录失败，请检查用户名和密码是否正确。</div>}
                {status.logout && <div>你已安全退出登录。</div>}
                {status.registered && <div>注册成功，现在可以直接登录。</div>}
              </div>
            )}

            <form data-login-enter action="/login" method="post" className="mt-10 grid gap-5">
              <label className="grid gap-2 text-sm uppercase tracking-[0.24em] text-black/45">
                用户名
                <input
                  name="username"
                  type="text"
                  required
                  autoComplete="username"
                  className="rounded-[1.2rem] border border-black/10 bg-white/80 px-5 py-4 text-base normal-case tracking-normal text-ink outline-none transition focus:border-bronze"
                />
              </label>
              <label className="grid gap-2 text-sm uppercase tracking-[0.24em] text-black/45">
                密码
                <input
                  name="password"
                  type="password"
                  required
                  autoComplete="current-password"
                  className="rounded-[1.2rem] border border-black/10 bg-white/80 px-5 py-4 text-base normal-case tracking-normal text-ink outline-none transition focus:border-bronze"
                />
              </label>
              <button
                type="submit"
                className="mt-2 rounded-full bg-ink px-6 py-4 text-sm font-semibold uppercase tracking-[0.22em] text-mist transition hover:bg-pine"
              >
                继续登录
              </button>
            </form>

            <div data-login-enter className="mt-auto pt-10 text-sm leading-7 text-black/55">
              默认管理员账号：<strong>admin / Admin@123</strong>
            </div>
          </div>
        </section>
      </div>
    </main>
  );
}
