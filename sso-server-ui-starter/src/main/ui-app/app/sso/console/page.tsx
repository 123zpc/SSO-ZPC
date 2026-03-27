"use client";

import { gsap } from "gsap";
import Link from "next/link";
import { useEffect, useRef, useState } from "react";

type SystemInfo = {
  brandName: string;
  subtitle: string;
  consoleTitle: string;
};

type UserProfile = {
  username: string;
  email: string;
  displayName: string;
  tenantCode: string;
  roles: string[];
};

type Dashboard = {
  metrics: {
    totalUsers: number;
    totalClients: number;
    loginsToday: number;
    tokensIssuedToday: number;
  };
  recentActivity: Array<{
    id: number;
    eventType: string;
    principal: string | null;
    clientId: string | null;
    sourceIp: string | null;
    detail: string | null;
    createdAt: string;
  }>;
  clients: Array<{
    clientId: string;
    enabled: boolean;
    redirectUris: string[];
    scopes: string[];
    grantTypes: string[];
    createdAt: string;
  }>;
};

const metricLabels = [
  ["用户数", "totalUsers"],
  ["客户端数", "totalClients"],
  ["今日登录", "loginsToday"],
  ["今日令牌", "tokensIssuedToday"]
] as const;

export default function ConsolePage() {
  const rootRef = useRef<HTMLDivElement>(null);
  const [systemInfo, setSystemInfo] = useState<SystemInfo | null>(null);
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [dashboard, setDashboard] = useState<Dashboard | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const ctx = gsap.context(() => {
      gsap.fromTo(
        "[data-console-enter]",
        { opacity: 0, y: 28 },
        { opacity: 1, y: 0, duration: 0.9, stagger: 0.07, ease: "power3.out" }
      );
    }, rootRef);
    return () => ctx.revert();
  }, [dashboard]);

  useEffect(() => {
    const load = async () => {
      const [systemRes, meRes, dashboardRes] = await Promise.all([
        fetch("/api/system/info"),
        fetch("/api/me"),
        fetch("/api/admin/dashboard")
      ]);

      if (meRes.status === 401 || dashboardRes.status === 401) {
        window.location.href = "/login";
        return;
      }

      if (dashboardRes.status === 403) {
        setLoading(false);
        return;
      }

      const [systemData, meData, dashboardData] = await Promise.all([
        systemRes.json(),
        meRes.json(),
        dashboardRes.json()
      ]);

      setSystemInfo(systemData);
      setProfile(meData);
      setDashboard(dashboardData);
      setLoading(false);
    };

    void load();
  }, []);

  if (loading) {
    return (
      <main className="mx-auto flex min-h-screen max-w-7xl items-center justify-center px-6 py-10 lg:px-10">
        <div className="panel rounded-[2rem] px-8 py-6 text-sm uppercase tracking-[0.28em] text-black/55">
          控制台加载中
        </div>
      </main>
    );
  }

  if (!dashboard || !profile || !systemInfo) {
    return (
      <main className="mx-auto flex min-h-screen max-w-7xl items-center justify-center px-6 py-10 lg:px-10">
        <div className="panel rounded-[2rem] px-8 py-6 text-base text-black/70">
          当前账号没有访问统一身份控制台的权限。
        </div>
      </main>
    );
  }

  return (
    <main ref={rootRef} className="mx-auto min-h-screen max-w-7xl px-6 py-8 lg:px-10">
      <section className="grid gap-8 lg:grid-cols-[0.78fr_1.22fr]">
        <div className="panel rounded-[2rem] p-8 lg:p-10">
          <div data-console-enter className="eyebrow text-black/65">
            {systemInfo.brandName}
          </div>
          <h1 data-console-enter className="display-copy mt-8 text-[3.4rem] leading-[0.9] text-ink lg:text-[4.8rem]">
            {systemInfo.consoleTitle}
          </h1>
          <p data-console-enter className="mt-6 text-base leading-7 text-black/65">
            {systemInfo.subtitle}
          </p>
          <div data-console-enter className="mt-10 rounded-[1.6rem] border border-black/10 bg-white/60 p-6">
            <div className="text-xs uppercase tracking-[0.28em] text-black/35">当前操作人</div>
            <div className="mt-4 text-2xl font-semibold text-ink">{profile.displayName}</div>
            <div className="mt-2 text-sm text-black/60">{profile.email}</div>
            <div className="mt-6 flex flex-wrap gap-2">
              {profile.roles.map((role) => (
                <span key={role} className="rounded-full border border-black/10 px-3 py-1 text-xs uppercase tracking-[0.2em] text-black/55">
                  {role.replace("ROLE_", "")}
                </span>
              ))}
            </div>
          </div>
          <div data-console-enter className="mt-8 flex flex-wrap gap-4 text-sm text-black/65">
            <Link href="/" className="magnetic-link">
              返回首页
            </Link>
            <a href="/logout" className="magnetic-link">
              退出登录
            </a>
          </div>
        </div>

        <div className="grid gap-5">
          <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-4">
            {metricLabels.map(([label, key]) => (
              <article key={label} data-console-enter className="panel rounded-[1.6rem] p-6">
                <div className="text-xs uppercase tracking-[0.28em] text-black/35">{label}</div>
                <div className="mt-6 text-4xl font-semibold text-ink">{dashboard.metrics[key]}</div>
              </article>
            ))}
          </div>

          <div className="grid gap-5 xl:grid-cols-[0.95fr_1.05fr]">
            <section data-console-enter className="panel rounded-[1.8rem] p-6">
              <div className="flex items-center justify-between">
                <h2 className="text-lg font-semibold text-ink">最近活动</h2>
                <span className="text-xs uppercase tracking-[0.28em] text-black/35">审计</span>
              </div>
              <div className="mt-6 grid gap-4">
                {dashboard.recentActivity.map((entry) => (
                  <article key={entry.id} className="rounded-[1.2rem] border border-black/8 bg-white/55 p-4">
                    <div className="flex items-center justify-between gap-4">
                      <strong className="text-sm uppercase tracking-[0.2em] text-pine">{entry.eventType}</strong>
                      <span className="text-xs text-black/45">{new Date(entry.createdAt).toLocaleString()}</span>
                    </div>
                    <div className="mt-3 text-sm leading-7 text-black/68">
                      {(entry.principal || "未知用户") + " / " + (entry.clientId || "无客户端")}
                    </div>
                    {entry.detail && <div className="text-sm leading-7 text-black/52">{entry.detail}</div>}
                  </article>
                ))}
              </div>
            </section>

            <section data-console-enter className="panel rounded-[1.8rem] p-6">
              <div className="flex items-center justify-between">
                <h2 className="text-lg font-semibold text-ink">已注册客户端</h2>
                <span className="text-xs uppercase tracking-[0.28em] text-black/35">OAuth</span>
              </div>
              <div className="mt-6 grid gap-4">
                {dashboard.clients.map((client) => (
                  <article key={client.clientId} className="rounded-[1.2rem] border border-black/8 bg-white/55 p-4">
                    <div className="flex items-center justify-between gap-4">
                      <strong className="text-base text-ink">{client.clientId}</strong>
                      <span className="rounded-full border border-black/10 px-3 py-1 text-[11px] uppercase tracking-[0.2em] text-black/55">
                        {client.enabled ? "启用中" : "已停用"}
                      </span>
                    </div>
                    <div className="mt-4 text-xs uppercase tracking-[0.24em] text-black/35">回调地址</div>
                    <div className="mt-2 text-sm leading-7 text-black/65">{client.redirectUris.join(" | ")}</div>
                    <div className="mt-4 text-xs uppercase tracking-[0.24em] text-black/35">授权范围</div>
                    <div className="mt-2 text-sm leading-7 text-black/65">{client.scopes.join(" ")}</div>
                  </article>
                ))}
              </div>
            </section>
          </div>
        </div>
      </section>
    </main>
  );
}
