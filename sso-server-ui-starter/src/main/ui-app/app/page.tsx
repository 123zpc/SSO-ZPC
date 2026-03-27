"use client";

import dynamic from "next/dynamic";
import Link from "next/link";
import { gsap } from "gsap";
import { useEffect, useRef } from "react";

const HeroCanvas = dynamic(() => import("@/components/hero-canvas").then((mod) => mod.HeroCanvas), {
  ssr: false
});

const features = [
  "统一登录、注册和授权能力集中在一个认证中心",
  "官方前端可插拔，可保留也可换成自研界面",
  "JWT、Refresh Token、审计日志和客户端接入统一沉淀",
  "签名密钥持久化到数据库，重启后不会整站令牌失效"
];

export default function HomePage() {
  const rootRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const ctx = gsap.context(() => {
      gsap.fromTo(
        "[data-enter]",
        { opacity: 0, y: 36 },
        { opacity: 1, y: 0, duration: 1.05, stagger: 0.12, ease: "power3.out" }
      );
    }, rootRef);

    return () => ctx.revert();
  }, []);

  return (
    <main ref={rootRef} className="relative overflow-hidden">
      <section className="mx-auto flex min-h-screen max-w-7xl flex-col justify-between px-6 py-8 lg:px-10">
        <div className="mb-10 flex items-center justify-between text-sm uppercase tracking-[0.3em] text-black/65">
          <span data-enter>ZPC SSO</span>
          <span data-enter>统一身份平台</span>
        </div>

        <div className="grid gap-10 lg:grid-cols-[1.1fr_0.9fr] lg:items-end">
          <div className="relative z-10 max-w-4xl">
            <span data-enter className="eyebrow mb-8 text-black/70">
              官方可选前端
            </span>
            <h1
              data-enter
              className="display-copy max-w-5xl text-[4rem] leading-[0.88] text-ink sm:text-[5.4rem] lg:text-[7.4rem]"
            >
              给所有业务系统准备一个统一、克制、可直接上线的身份入口。
            </h1>
            <p data-enter className="mt-8 max-w-2xl text-lg leading-8 text-black/72">
              一个可品牌化的 SSO 前端，带有更现代的动态表现，也保留了后端可独立接入、可完全替换的工程边界。
            </p>
            <div data-enter className="mt-10 flex flex-wrap gap-4">
              <Link
                href="/login"
                className="rounded-full bg-ink px-6 py-3 text-sm font-semibold uppercase tracking-[0.2em] text-mist transition hover:bg-pine"
              >
                进入登录
              </Link>
              <Link
                href="/sso/console"
                className="rounded-full border border-black/15 px-6 py-3 text-sm font-semibold uppercase tracking-[0.2em] text-ink transition hover:border-bronze hover:text-bronze"
              >
                打开控制台
              </Link>
            </div>
          </div>

          <div data-enter className="panel relative min-h-[24rem] rounded-[2.2rem] p-8 lg:min-h-[32rem]">
            <HeroCanvas />
            <div className="relative z-10 mt-auto flex h-full flex-col justify-end">
              <p className="max-w-sm text-sm uppercase tracking-[0.28em] text-black/45">Awwwards-inspired editorial motion</p>
              <p className="mt-4 max-w-md text-lg leading-8 text-black/72">
                用更具编排感的布局、纸感纹理、三维雕塑和克制动画，避免常见后台模板那种一眼 AI 味。
              </p>
            </div>
          </div>
        </div>

        <div className="mt-14 grid gap-5 lg:grid-cols-4">
          {features.map((feature) => (
            <article key={feature} data-enter className="panel rounded-[1.7rem] p-6">
              <div className="text-xs uppercase tracking-[0.28em] text-black/35">能力</div>
              <p className="mt-6 text-base leading-7 text-black/72">{feature}</p>
            </article>
          ))}
        </div>
      </section>
    </main>
  );
}
