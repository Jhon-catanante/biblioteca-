"use strict";

/* ======================================================================
   Estado / helpers de API
   ====================================================================== */
const state = {
    token: localStorage.getItem("token") || null,
    role: localStorage.getItem("role") || null,
    nome: localStorage.getItem("nome") || null,
    view: "livros",
    pagina: { livros: 0, leitores: 0, emprestimos: 0 },
    filtroStatus: "",
    busca: { livros: "", leitores: "" },
};
const cache = { livros: [], leitores: [], emprestimos: [], usuarios: [], configuracoes: [] };

const isAdmin = () => state.role === "ADMIN";

async function api(method, path, body) {
    const opts = { method, headers: {} };
    if (state.token) opts.headers["Authorization"] = "Bearer " + state.token;
    if (body !== undefined) {
        opts.headers["Content-Type"] = "application/json";
        opts.body = JSON.stringify(body);
    }
    const resp = await fetch(path, opts);
    if (resp.status === 401) {
        logout();
        throw new Error("Sessao expirada. Entre novamente.");
    }
    let dados = null;
    const texto = await resp.text();
    if (texto) {
        try { dados = JSON.parse(texto); } catch { dados = texto; }
    }
    if (!resp.ok) {
        const msg = (dados && dados.mensagem) ||
            (dados && dados.detalhes && dados.detalhes.join("; ")) ||
            (typeof dados === "string" && dados) ||
            ("Erro " + resp.status);
        throw new Error(msg);
    }
    return dados;
}

/* ======================================================================
   Toast
   ====================================================================== */
let toastTimer;
function toast(msg, tipo = "ok") {
    const t = document.getElementById("toast");
    t.textContent = msg;
    t.className = "toast " + tipo;
    t.hidden = false;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => (t.hidden = true), 3500);
}

/* ======================================================================
   Modal de formulario
   ====================================================================== */
const modal = document.getElementById("modal");
const modalForm = document.getElementById("modal-form");
let camposAtuais = [];
let handlerAtual = null;

function abrirForm(titulo, campos, handler, textoOk = "Salvar") {
    camposAtuais = campos;
    handlerAtual = handler;
    document.getElementById("modal-titulo").textContent = titulo;
    document.getElementById("modal-ok").textContent = textoOk;
    const erro = document.getElementById("modal-erro");
    erro.hidden = true;
    document.getElementById("modal-campos").innerHTML = campos.map(campoHtml).join("");
    modal.showModal();
}

function campoHtml(c) {
    const v = c.value ?? "";
    if (c.type === "select") {
        const ops = c.options.map(o =>
            `<option value="${o.value}" ${String(o.value) === String(v) ? "selected" : ""}>${o.label}</option>`).join("");
        return `<label>${c.label}<select name="${c.name}" ${c.required ? "required" : ""}>${ops}</select></label>`;
    }
    return `<label>${c.label}<input name="${c.name}" type="${c.type || "text"}" value="${escapeAttr(v)}"
            ${c.required ? "required" : ""} ${c.min != null ? `min="${c.min}"` : ""} ${c.step ? `step="${c.step}"` : ""}></label>`;
}

modalForm.addEventListener("submit", async (e) => {
    const okClicado = e.submitter && e.submitter.value === "ok";
    if (!okClicado) { handlerAtual = null; return; } // cancelar -> deixa fechar
    e.preventDefault();
    const dados = {};
    for (const c of camposAtuais) {
        const el = modalForm.elements[c.name];
        let val = el.value.trim();
        if (val === "") { dados[c.name] = null; continue; }
        dados[c.name] = c.type === "number" ? Number(val) : val;
    }
    const btn = document.getElementById("modal-ok");
    btn.disabled = true;
    try {
        await handlerAtual(dados);
        modal.close();
        handlerAtual = null;
    } catch (err) {
        const erro = document.getElementById("modal-erro");
        erro.textContent = err.message;
        erro.hidden = false;
    } finally {
        btn.disabled = false;
    }
});

/* ======================================================================
   Login / Logout
   ====================================================================== */
document.getElementById("form-login").addEventListener("submit", async (e) => {
    e.preventDefault();
    const erro = document.getElementById("login-erro");
    erro.hidden = true;
    try {
        const r = await api("POST", "/api/auth/login", {
            email: document.getElementById("login-email").value,
            senha: document.getElementById("login-senha").value,
        });
        state.token = r.token;
        state.role = r.role;
        state.nome = r.nome;
        localStorage.setItem("token", r.token);
        localStorage.setItem("role", r.role);
        localStorage.setItem("nome", r.nome);
        iniciarApp();
    } catch (err) {
        erro.textContent = err.message;
        erro.hidden = false;
    }
});

function logout() {
    state.token = state.role = state.nome = null;
    localStorage.clear();
    document.getElementById("tela-app").hidden = true;
    document.getElementById("tela-login").hidden = false;
}
document.getElementById("btn-logout").addEventListener("click", logout);

/* ======================================================================
   Shell / navegacao
   ====================================================================== */
const VIEWS = [
    { id: "livros", label: "Livros" },
    { id: "leitores", label: "Leitores" },
    { id: "emprestimos", label: "Emprestimos" },
    { id: "regras", label: "Regras de negocio" },
    { id: "usuarios", label: "Usuarios", admin: true },
];

function iniciarApp() {
    document.getElementById("tela-login").hidden = true;
    document.getElementById("tela-app").hidden = false;
    document.getElementById("usuario-info").textContent = `${state.nome} (${state.role})`;
    const nav = document.getElementById("nav");
    nav.innerHTML = VIEWS.filter(v => !v.admin || isAdmin())
        .map(v => `<button data-view="${v.id}">${v.label}</button>`).join("");
    nav.querySelectorAll("button").forEach(b =>
        b.addEventListener("click", () => irPara(b.dataset.view)));
    irPara("livros");
}

function irPara(view) {
    state.view = view;
    document.querySelectorAll("#nav button").forEach(b =>
        b.classList.toggle("ativo", b.dataset.view === view));
    render();
}

async function render() {
    const el = document.getElementById("conteudo");
    el.innerHTML = `<p class="muted">Carregando...</p>`;
    try {
        if (state.view === "livros") await viewLivros(el);
        else if (state.view === "leitores") await viewLeitores(el);
        else if (state.view === "emprestimos") await viewEmprestimos(el);
        else if (state.view === "regras") await viewRegras(el);
        else if (state.view === "usuarios") await viewUsuarios(el);
    } catch (err) {
        el.innerHTML = `<p class="erro">${err.message}</p>`;
    }
}

/* ======================================================================
   Delegacao de cliques (botoes das tabelas)
   ====================================================================== */
document.getElementById("conteudo").addEventListener("click", (e) => {
    const btn = e.target.closest("[data-acao]");
    if (!btn) return;
    const id = btn.dataset.id ? Number(btn.dataset.id) : null;
    ACOES[btn.dataset.acao]?.(id, btn);
});

/* ======================================================================
   Utilitarios de UI
   ====================================================================== */
function escapeHtml(s) {
    return String(s ?? "").replace(/[&<>"']/g, c =>
        ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}
function escapeAttr(s) { return escapeHtml(s).replace(/`/g, "&#96;"); }
function fmtData(d) { return d ? d.split("-").reverse().join("/") : "-"; }

function tabela(colunas, linhas) {
    if (!linhas.length) return `<div class="tabela-wrap"><p class="vazio">Nenhum registro.</p></div>`;
    return `<div class="tabela-wrap"><table>
        <thead><tr>${colunas.map(c => `<th>${c}</th>`).join("")}</tr></thead>
        <tbody>${linhas.join("")}</tbody></table></div>`;
}

function paginacao(view, page) {
    return `<div class="paginacao">
        <button class="btn sm" data-acao="pagina" data-delta="-1" ${page.number === 0 ? "disabled" : ""}>&laquo; Anterior</button>
        <span class="muted">Pagina ${page.number + 1} de ${Math.max(page.totalPages, 1)}</span>
        <button class="btn sm" data-acao="pagina" data-delta="1" ${page.number + 1 >= page.totalPages ? "disabled" : ""}>Proxima &raquo;</button>
    </div>`;
}

/* ======================================================================
   VIEW: Livros
   ====================================================================== */
async function viewLivros(el) {
    const p = state.pagina.livros;
    const q = state.busca.livros;
    const page = await api("GET", `/api/livros?page=${p}&size=20&sort=titulo${q ? "&busca=" + encodeURIComponent(q) : ""}`);
    cache.livros = page.content;

    const linhas = page.content.map(l => `<tr>
        <td>${escapeHtml(l.titulo)}</td>
        <td>${escapeHtml(l.autor)}</td>
        <td>${escapeHtml(l.isbn) || "-"}</td>
        <td>${l.anoPublicacao ?? "-"}</td>
        <td>${l.quantidadeDisponivel} / ${l.quantidadeTotal}</td>
        <td>
            <button class="btn sm" data-acao="livro-editar" data-id="${l.id}">Editar</button>
            ${isAdmin() ? `<button class="btn sm danger" data-acao="livro-excluir" data-id="${l.id}">Excluir</button>` : ""}
        </td></tr>`);

    el.innerHTML = `
        <div class="toolbar">
            <h2>Livros</h2>
            <input id="busca-livros" placeholder="Buscar titulo/autor" value="${escapeAttr(q)}">
            <button class="btn" data-acao="livros-buscar">Buscar</button>
            <button class="btn primary" data-acao="livro-novo">+ Novo livro</button>
        </div>
        ${tabela(["Titulo", "Autor", "ISBN", "Ano", "Disp. / Total", "Acoes"], linhas)}
        ${paginacao("livros", page)}`;

    document.getElementById("busca-livros").addEventListener("keydown", (ev) => {
        if (ev.key === "Enter") { state.busca.livros = ev.target.value; state.pagina.livros = 0; render(); }
    });
}

/* ======================================================================
   VIEW: Leitores
   ====================================================================== */
async function viewLeitores(el) {
    const p = state.pagina.leitores;
    const q = state.busca.leitores;
    const page = await api("GET", `/api/leitores?page=${p}&size=20&sort=nome${q ? "&busca=" + encodeURIComponent(q) : ""}`);
    cache.leitores = page.content;

    const linhas = page.content.map(l => `<tr>
        <td>${escapeHtml(l.nome)}</td>
        <td>${escapeHtml(l.matricula)}</td>
        <td>${escapeHtml(l.turma) || "-"}</td>
        <td>${escapeHtml(l.email) || "-"}</td>
        <td>${l.ativo ? "Ativo" : "Inativo"}</td>
        <td>
            <button class="btn sm" data-acao="leitor-editar" data-id="${l.id}">Editar</button>
            <button class="btn sm" data-acao="leitor-ativo" data-id="${l.id}">${l.ativo ? "Inativar" : "Ativar"}</button>
        </td></tr>`);

    el.innerHTML = `
        <div class="toolbar">
            <h2>Leitores</h2>
            <input id="busca-leitores" placeholder="Buscar nome/matricula" value="${escapeAttr(q)}">
            <button class="btn" data-acao="leitores-buscar">Buscar</button>
            <button class="btn primary" data-acao="leitor-novo">+ Novo leitor</button>
        </div>
        ${tabela(["Nome", "Matricula", "Turma", "E-mail", "Situacao", "Acoes"], linhas)}
        ${paginacao("leitores", page)}`;

    document.getElementById("busca-leitores").addEventListener("keydown", (ev) => {
        if (ev.key === "Enter") { state.busca.leitores = ev.target.value; state.pagina.leitores = 0; render(); }
    });
}

/* ======================================================================
   VIEW: Emprestimos
   ====================================================================== */
async function viewEmprestimos(el) {
    const p = state.pagina.emprestimos;
    const f = state.filtroStatus;
    const page = await api("GET", `/api/emprestimos?page=${p}&size=20&sort=dataEmprestimo,desc${f ? "&status=" + f : ""}`);
    cache.emprestimos = page.content;

    const linhas = page.content.map(e => `<tr>
        <td>${escapeHtml(e.livroTitulo)}</td>
        <td>${escapeHtml(e.leitorNome)}<br><span class="muted">${escapeHtml(e.leitorMatricula)}</span></td>
        <td>${fmtData(e.dataEmprestimo)}</td>
        <td>${fmtData(e.dataPrevistaDevolucao)}${e.prorrogacoes ? ` <span class="muted">(${e.prorrogacoes}x)</span>` : ""}</td>
        <td>${fmtData(e.dataDevolucaoReal)}</td>
        <td><span class="badge ${e.status}">${e.status}</span>${e.diasEmAtraso ? ` <span class="muted">${e.diasEmAtraso}d</span>` : ""}</td>
        <td>
            ${!e.dataDevolucaoReal ? `<button class="btn sm" data-acao="emp-devolver" data-id="${e.id}">Devolver</button>` : ""}
            ${!e.dataDevolucaoReal && isAdmin() ? `<button class="btn sm" data-acao="emp-prorrogar" data-id="${e.id}">Prorrogar</button>` : ""}
        </td></tr>`);

    el.innerHTML = `
        <div class="toolbar">
            <h2>Emprestimos</h2>
            <select id="filtro-status">
                <option value="">Todos</option>
                <option value="EMPRESTADO">Em aberto</option>
                <option value="ATRASADO">Atrasados</option>
                <option value="DEVOLVIDO">Devolvidos</option>
            </select>
            <button class="btn primary" data-acao="emp-novo">+ Novo emprestimo</button>
        </div>
        ${tabela(["Livro", "Leitor", "Emprestimo", "Prazo", "Devolucao", "Status", "Acoes"], linhas)}
        ${paginacao("emprestimos", page)}`;

    const sel = document.getElementById("filtro-status");
    sel.value = f;
    sel.addEventListener("change", () => { state.filtroStatus = sel.value; state.pagina.emprestimos = 0; render(); });
}

/* ======================================================================
   VIEW: Regras de negocio
   ====================================================================== */
async function viewRegras(el) {
    const regras = await api("GET", "/api/configuracoes");
    cache.configuracoes = regras;
    const linhas = regras.map(c => `<tr>
        <td><code>${escapeHtml(c.chave)}</code></td>
        <td><strong>${escapeHtml(c.valor)}</strong></td>
        <td class="muted">${escapeHtml(c.descricao)}</td>
        <td>${isAdmin() ? `<button class="btn sm" data-acao="regra-editar" data-id="${c.chave}">Alterar</button>` : ""}</td>
    </tr>`);
    el.innerHTML = `
        <div class="toolbar"><h2>Regras de negocio</h2></div>
        <p class="muted">${isAdmin() ? "Voce pode ajustar os parametros abaixo." : "Somente ADMIN pode alterar."}</p>
        ${tabela(["Chave", "Valor", "Descricao", ""], linhas)}`;
}

/* ======================================================================
   VIEW: Usuarios (admin)
   ====================================================================== */
async function viewUsuarios(el) {
    const us = await api("GET", "/api/usuarios");
    cache.usuarios = us;
    const linhas = us.map(u => `<tr>
        <td>${escapeHtml(u.nome)}</td>
        <td>${escapeHtml(u.email)}</td>
        <td>${u.role}</td>
        <td>${u.ativo ? "Ativo" : "Inativo"}</td>
        <td>
            <button class="btn sm" data-acao="usuario-editar" data-id="${u.id}">Editar</button>
            <button class="btn sm" data-acao="usuario-senha" data-id="${u.id}">Senha</button>
        </td></tr>`);
    el.innerHTML = `
        <div class="toolbar">
            <h2>Usuarios do sistema</h2>
            <button class="btn primary" data-acao="usuario-novo">+ Novo usuario</button>
        </div>
        ${tabela(["Nome", "E-mail", "Perfil", "Situacao", "Acoes"], linhas)}`;
}

/* ======================================================================
   Acoes
   ====================================================================== */
const ACOES = {
    pagina: (_id, btn) => {
        state.pagina[state.view] += Number(btn.dataset.delta);
        render();
    },
    "livros-buscar": () => {
        state.busca.livros = document.getElementById("busca-livros").value;
        state.pagina.livros = 0;
        render();
    },
    "leitores-buscar": () => {
        state.busca.leitores = document.getElementById("busca-leitores").value;
        state.pagina.leitores = 0;
        render();
    },

    /* ---- Livros ---- */
    "livro-novo": () => abrirForm("Novo livro", [
        { name: "titulo", label: "Titulo", required: true },
        { name: "autor", label: "Autor", required: true },
        { name: "isbn", label: "ISBN" },
        { name: "anoPublicacao", label: "Ano de publicacao", type: "number" },
        { name: "quantidadeTotal", label: "Quantidade de exemplares", type: "number", required: true, min: 0 },
    ], async (d) => {
        await api("POST", "/api/livros", d);
        toast("Livro cadastrado.");
        render();
    }),
    "livro-editar": (id) => {
        const l = cache.livros.find(x => x.id === id);
        abrirForm("Editar livro", [
            { name: "titulo", label: "Titulo", value: l.titulo, required: true },
            { name: "autor", label: "Autor", value: l.autor, required: true },
            { name: "isbn", label: "ISBN", value: l.isbn },
            { name: "anoPublicacao", label: "Ano de publicacao", type: "number", value: l.anoPublicacao },
            { name: "quantidadeTotal", label: "Quantidade de exemplares", type: "number", value: l.quantidadeTotal, required: true, min: 0 },
        ], async (d) => {
            await api("PUT", `/api/livros/${id}`, d);
            toast("Livro atualizado.");
            render();
        });
    },
    "livro-excluir": async (id) => {
        const l = cache.livros.find(x => x.id === id);
        if (!confirm(`Excluir o livro "${l.titulo}"?`)) return;
        try {
            await api("DELETE", `/api/livros/${id}`);
            toast("Livro excluido.");
            render();
        } catch (err) { toast(err.message, "err"); }
    },

    /* ---- Leitores ---- */
    "leitor-novo": () => abrirForm("Novo leitor", [
        { name: "nome", label: "Nome", required: true },
        { name: "matricula", label: "Matricula", required: true },
        { name: "turma", label: "Turma" },
        { name: "email", label: "E-mail", type: "email" },
        { name: "telefone", label: "Telefone" },
    ], async (d) => {
        await api("POST", "/api/leitores", d);
        toast("Leitor cadastrado.");
        render();
    }),
    "leitor-editar": (id) => {
        const l = cache.leitores.find(x => x.id === id);
        abrirForm("Editar leitor", [
            { name: "nome", label: "Nome", value: l.nome, required: true },
            { name: "matricula", label: "Matricula", value: l.matricula, required: true },
            { name: "turma", label: "Turma", value: l.turma },
            { name: "email", label: "E-mail", type: "email", value: l.email },
            { name: "telefone", label: "Telefone", value: l.telefone },
        ], async (d) => {
            await api("PUT", `/api/leitores/${id}`, d);
            toast("Leitor atualizado.");
            render();
        });
    },
    "leitor-ativo": async (id) => {
        const l = cache.leitores.find(x => x.id === id);
        try {
            await api("PATCH", `/api/leitores/${id}/ativo?valor=${!l.ativo}`);
            toast("Situacao alterada.");
            render();
        } catch (err) { toast(err.message, "err"); }
    },

    /* ---- Emprestimos ---- */
    "emp-novo": async () => {
        const [livros, leitores] = await Promise.all([
            api("GET", "/api/livros?size=500&sort=titulo"),
            api("GET", "/api/leitores?size=500&sort=nome"),
        ]);
        const opLivros = livros.content.filter(l => l.quantidadeDisponivel > 0)
            .map(l => ({ value: l.id, label: `${l.titulo} (${l.quantidadeDisponivel} disp.)` }));
        const opLeitores = leitores.content.filter(l => l.ativo)
            .map(l => ({ value: l.id, label: `${l.nome} - ${l.matricula}` }));
        if (!opLivros.length) return toast("Nenhum livro com exemplar disponivel.", "err");
        if (!opLeitores.length) return toast("Nenhum leitor ativo cadastrado.", "err");
        abrirForm("Novo emprestimo", [
            { name: "livroId", label: "Livro", type: "select", options: opLivros, required: true },
            { name: "leitorId", label: "Leitor", type: "select", options: opLeitores, required: true },
            { name: "dataPrevistaDevolucao", label: "Prazo (vazio = regra padrao)", type: "date" },
            { name: "observacao", label: "Observacao" },
        ], async (d) => {
            await api("POST", "/api/emprestimos", d);
            toast("Emprestimo registrado.");
            render();
        }, "Registrar");
    },
    "emp-devolver": async (id) => {
        if (!confirm("Confirmar devolucao deste livro?")) return;
        try {
            await api("POST", `/api/emprestimos/${id}/devolucao`, {});
            toast("Devolucao registrada.");
            render();
        } catch (err) { toast(err.message, "err"); }
    },
    "emp-prorrogar": (id) => abrirForm("Prorrogar prazo", [
        { name: "diasAdicionais", label: "Dias adicionais", type: "number", value: 7, min: 1 },
        { name: "motivo", label: "Motivo" },
    ], async (d) => {
        await api("POST", `/api/emprestimos/${id}/prorrogacao`, d);
        toast("Prazo prorrogado.");
        render();
    }, "Prorrogar"),

    /* ---- Regras ---- */
    "regra-editar": (_id, btn) => {
        const chave = btn.dataset.id;
        const c = cache.configuracoes.find(x => x.chave === chave);
        abrirForm(`Alterar ${chave}`, [
            { name: "valor", label: c.descricao || "Valor", value: c.valor, required: true },
        ], async (d) => {
            await api("PUT", `/api/configuracoes/${chave}`, d);
            toast("Regra atualizada.");
            render();
        });
    },

    /* ---- Usuarios ---- */
    "usuario-novo": () => abrirForm("Novo usuario", [
        { name: "nome", label: "Nome", required: true },
        { name: "email", label: "E-mail", type: "email", required: true },
        { name: "senha", label: "Senha (min. 6)", type: "password", required: true },
        { name: "role", label: "Perfil", type: "select", required: true, options: [
            { value: "FUNCIONARIO", label: "Funcionario" }, { value: "ADMIN", label: "Administrador" }] },
    ], async (d) => {
        await api("POST", "/api/usuarios", d);
        toast("Usuario criado.");
        render();
    }),
    "usuario-editar": (id) => {
        const u = cache.usuarios.find(x => x.id === id);
        abrirForm("Editar usuario", [
            { name: "nome", label: "Nome", value: u.nome, required: true },
            { name: "email", label: "E-mail", type: "email", value: u.email, required: true },
            { name: "role", label: "Perfil", type: "select", value: u.role, required: true, options: [
                { value: "FUNCIONARIO", label: "Funcionario" }, { value: "ADMIN", label: "Administrador" }] },
        ], async (d) => {
            await api("PUT", `/api/usuarios/${id}`, d);
            toast("Usuario atualizado.");
            render();
        });
    },
    "usuario-senha": (id) => abrirForm("Definir nova senha", [
        { name: "novaSenha", label: "Nova senha (min. 6)", type: "password", required: true },
    ], async (d) => {
        await api("PATCH", `/api/usuarios/${id}/senha`, d);
        toast("Senha alterada.");
    }, "Alterar"),
};

/* ======================================================================
   Boot
   ====================================================================== */
if (state.token) iniciarApp();
