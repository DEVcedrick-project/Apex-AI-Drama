// Cloudflare Worker: Streams R2 video metadata, syncs Supabase, & forwards reports to Telegram
export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const cors = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type, Authorization"
    };
    if (request.method === "OPTIONS") return new Response(null, { headers: cors });

    if (url.pathname === "/api/report" && request.method === "POST") {
      const body = await request.json();
      // 1. Forward report alert to Telegram Admin Bot
      if (env.TELEGRAM_BOT_TOKEN && env.TELEGRAM_ADMIN_CHAT_ID) {
        const text = `New Apex AI Drama Report\nCategory: ${body.category}\nSeries: ${body.target || "N/A"}\nIssue: ${body.desc}`;
        await fetch(`https://api.telegram.org/bot${env.TELEGRAM_BOT_TOKEN}/sendMessage`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ chat_id: env.TELEGRAM_ADMIN_CHAT_ID, text })
        });
      }
      // 2. Save report in Supabase
      if (env.SUPABASE_URL && env.SUPABASE_SERVICE_ROLE_KEY) {
        await fetch(`${env.SUPABASE_URL}/rest/v1/reports`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            "apikey": env.SUPABASE_SERVICE_ROLE_KEY,
            "Authorization": `Bearer ${env.SUPABASE_SERVICE_ROLE_KEY}`
          },
          body: JSON.stringify({
            user_handle: body.handle || "@GuestViewer",
            category: body.category,
            target_series: body.target || "",
            description: body.desc
          })
        });
      }
      return new Response(JSON.stringify({ ok: true }), {
        headers: { ...cors, "Content-Type": "application/json" }
      });
    }

    return new Response(JSON.stringify({ service: "Apex AI Drama API", status: "ok" }), {
      headers: { ...cors, "Content-Type": "application/json" }
    });
  }
};
