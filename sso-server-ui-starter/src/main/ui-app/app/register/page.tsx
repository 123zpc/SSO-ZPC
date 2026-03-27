"use client";

import Link from "next/link";
import { gsap } from "gsap";
import { useRouter } from "next/navigation";
import { FormEvent, useEffect, useRef, useState } from "react";

export default function RegisterPage() {
  const router = useRouter();
  const rootRef = useRef<HTMLDivElement>(null);
  const [message, setMessage] = useState<string>("");
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    const ctx = gsap.context(() => {
      gsap.fromTo(
        "[data-register-enter]",
        { opacity: 0, y: 26 },
        { opacity: 1, y: 0, duration: 0.95, stagger: 0.08, ease: "power3.out" }
      );
    }, rootRef);
    return () => ctx.revert();
  }, []);

  const onSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setSubmitting(true);
    setMessage("");

    const form = new FormData(event.currentTarget);
    const payload = {
      username: String(form.get("username") ?? ""),
      email: String(form.get("email") ?? ""),
      password: String(form.get("password") ?? ""),
      displayName: String(form.get("displayName") ?? ""),
      tenantCode: String(form.get("tenantCode") ?? "default")
    };

    const response = await fetch("/api/auth/register", {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(payload)
    });

    if (response.ok) {
      router.push("/login?registered=1");
      return;
    }

    const errorBody = await response.json().catch(() => ({ message: "Registration failed" }));
    setMessage(errorBody.message ?? "Registration failed");
    setSubmitting(false);
  };

  return (
    <main ref={rootRef} className="mx-auto min-h-screen max-w-5xl px-6 py-8 lg:px-10">
      <section className="panel grid gap-8 rounded-[2rem] p-8 lg:grid-cols-[0.95fr_1.05fr] lg:p-10">
        <div>
          <div data-register-enter className="eyebrow text-black/65">
            创建账号
          </div>
          <h1 data-register-enter className="display-copy mt-8 text-[3.4rem] leading-[0.9] text-ink lg:text-[5rem]">
            为新的用户或租户接入统一身份系统。
          </h1>
          <p data-register-enter className="mt-6 max-w-md text-base leading-7 text-black/65">
            官方注册页保持轻量，适合开箱即用，也不会妨碍你后续切换为自研前端。
          </p>
          <Link data-register-enter href="/login" className="magnetic-link mt-8 text-sm text-black/65">
            返回登录
          </Link>
        </div>

        <form data-register-enter onSubmit={onSubmit} className="grid gap-5">
          <label className="grid gap-2 text-sm uppercase tracking-[0.24em] text-black/45">
            用户名
            <input
              name="username"
              required
              className="rounded-[1.2rem] border border-black/10 bg-white/80 px-5 py-4 text-base normal-case tracking-normal text-ink outline-none transition focus:border-bronze"
            />
          </label>
          <label className="grid gap-2 text-sm uppercase tracking-[0.24em] text-black/45">
            Email
            <input
              name="email"
              type="email"
              required
              className="rounded-[1.2rem] border border-black/10 bg-white/80 px-5 py-4 text-base normal-case tracking-normal text-ink outline-none transition focus:border-bronze"
            />
          </label>
          <label className="grid gap-2 text-sm uppercase tracking-[0.24em] text-black/45">
            显示名称
            <input
              name="displayName"
              required
              className="rounded-[1.2rem] border border-black/10 bg-white/80 px-5 py-4 text-base normal-case tracking-normal text-ink outline-none transition focus:border-bronze"
            />
          </label>
          <label className="grid gap-2 text-sm uppercase tracking-[0.24em] text-black/45">
            租户编码
            <input
              name="tenantCode"
              defaultValue="default"
              className="rounded-[1.2rem] border border-black/10 bg-white/80 px-5 py-4 text-base normal-case tracking-normal text-ink outline-none transition focus:border-bronze"
            />
          </label>
          <label className="grid gap-2 text-sm uppercase tracking-[0.24em] text-black/45">
            密码
            <input
              name="password"
              type="password"
              required
              className="rounded-[1.2rem] border border-black/10 bg-white/80 px-5 py-4 text-base normal-case tracking-normal text-ink outline-none transition focus:border-bronze"
            />
          </label>

          {message && (
            <div className="rounded-[1.2rem] border border-red-200 bg-red-50/70 px-5 py-4 text-sm text-red-700">
              {message}
            </div>
          )}

          <button
            type="submit"
            disabled={submitting}
            className="mt-3 rounded-full bg-ink px-6 py-4 text-sm font-semibold uppercase tracking-[0.22em] text-mist transition hover:bg-pine disabled:cursor-not-allowed disabled:opacity-70"
          >
            {submitting ? "创建中..." : "创建账号"}
          </button>
        </form>
      </section>
    </main>
  );
}
