import { FormEvent, useEffect, useState } from "react";

type ToolSummary = { name: string; status: string; data?: { orderNo: string; status: string; warehouse: string; exceptionMessage: string } };
type AssistantResponse = { traceId: string; answer: string; citations: { sourceId: string; title: string }[]; tools: ToolSummary[] };
type Message = { role: "user" | "assistant"; content: string; detail?: AssistantResponse };
const API = "http://localhost:8081/api/v1";

export default function App() {
  const [conversationId, setConversationId] = useState<string>();
  const [messages, setMessages] = useState<Message[]>([]);
  const [content, setContent] = useState("SO20260711001 为什么没有发货？");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    void fetch(API + "/conversations", {
      method: "POST", headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ tenantId: "demo-oms", userId: "operator-1" }),
    }).then((response) => response.json()).then((conversation) => setConversationId(conversation.id));
  }, []);

  async function send(event: FormEvent) {
    event.preventDefault();
    if (!conversationId || !content.trim() || loading) return;
    const question = content.trim();
    setMessages((items) => [...items, { role: "user", content: question }]);
    setContent(""); setLoading(true);
    try {
      const response = await fetch(API + "/conversations/" + conversationId + "/messages", {
        method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ content: question }),
      });
      if (!response.ok) throw new Error("请求失败，请确认后端已启动。");
      const answer: AssistantResponse = await response.json();
      setMessages((items) => [...items, { role: "assistant", content: answer.answer, detail: answer }]);
    } catch (error) {
      setMessages((items) => [...items, { role: "assistant", content: error instanceof Error ? error.message : "请求失败。" }]);
    } finally { setLoading(false); }
  }

  return <main className="shell">
    <aside>
      <p className="eyebrow">DEMO OMS · READ ONLY</p><h1>Business<br />Copilot</h1>
      <p className="muted">可解释、可审计、受策略控制的业务助手。</p>
      <div className="status"><span /> {conversationId ? "会话已就绪" : "正在创建安全会话"}</div>
      <div className="examples"><p>可试试</p>
        {["SO20260711001 为什么没有发货？", "查订单 SO20260711002", "SO20260711003 状态是什么？"].map((example) =>
          <button key={example} onClick={() => setContent(example)}>{example}</button>)}
      </div>
    </aside>
    <section className="workspace">
      <header><div><p className="eyebrow">ORDER OPERATIONS ASSISTANT</p><h2>订单运营助手</h2></div><span className="pill">受控只读工具</span></header>
      <div className="messages">
        {messages.length === 0 && <div className="empty">输入订单号，查看由工具事实与 SOP 依据支撑的诊断结果。</div>}
        {messages.map((message, index) => <article className={"message " + message.role} key={index}>
          <p>{message.content}</p>
          {message.detail?.tools.map((tool) => tool.data && <div className="evidence" key={tool.name}>
            <strong>工具依据 · {tool.name}</strong><span>{tool.data.orderNo} · {tool.data.status} · {tool.data.warehouse}</span><span>{tool.data.exceptionMessage}</span>
          </div>)}
          {message.detail?.citations.map((citation) => <small className="citation" key={citation.sourceId}>引用：{citation.title}</small>)}
          {message.detail && <small className="trace">审计 traceId：{message.detail.traceId}</small>}
        </article>)}
        {loading && <article className="message assistant">正在调用受控业务工具…</article>}
      </div>
      <form onSubmit={send}><input aria-label="问题" value={content} onChange={(event) => setContent(event.target.value)} placeholder="例如：SO20260711001 为什么没有发货？" /><button disabled={!conversationId || loading} type="submit">发送</button></form>
    </section>
  </main>;
}
