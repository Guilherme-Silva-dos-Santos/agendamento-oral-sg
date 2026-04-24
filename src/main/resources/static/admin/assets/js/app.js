(function () {
  "use strict";

  var profisList = [];
  var servList = [];

  function $(id) {
    return document.getElementById(id);
  }

  function showToast(msg, isErr) {
    var t = $("toast");
    t.textContent = msg;
    t.className = "toast " + (isErr ? "toast--err" : "toast--ok");
    clearTimeout(t._hide);
    t._hide = setTimeout(function () {
      t.className = "toast";
      t.textContent = "";
    }, 4000);
  }

  function parseErr(res, text) {
    try {
      var j = JSON.parse(text);
      if (j.mensagem) return j.mensagem;
    } catch (e) {}
    return "Erro " + res.status + " ao comunicar com o servidor.";
  }

  async function api(path, options) {
    options = options || {};
    var headers = options.headers || {};
    if (!headers["Content-Type"] && options.body && typeof options.body === "string") {
      headers["Content-Type"] = "application/json";
    }
    var res = await fetch(path, {
      credentials: "same-origin",
      headers: headers,
      method: options.method || "GET",
      body: options.body,
    });
    var text = await res.text();
    if (res.status === 401) {
      var err = new Error("Sessão encerrada ou acesso não autorizado.");
      err.code = 401;
      throw err;
    }
    if (!res.ok) {
      throw new Error(text ? parseErr(res, text) : "Não foi possível concluir a operação.");
    }
    if (res.status === 204 || !text) return null;
    return JSON.parse(text);
  }

  function cadastroLabel(s) {
    if (s === "ATIVO") return "Ativo";
    if (s === "INATIVO") return "Inativo";
    return s || "—";
  }

  function statusLabel(code) {
    var map = {
      PENDENTE: "Pendente",
      CONFIRMADO: "Confirmado",
      CANCELADO: "Cancelado",
      CONCLUIDO: "Concluído",
    };
    var k = code == null ? "" : String(code).toUpperCase();
    return map[k] || String(code || "");
  }

  function badgeClass(status) {
    var s = (status || "").toLowerCase();
    if (s === "pendente") return "badge--pendente";
    if (s === "confirmado") return "badge--confirmado";
    if (s === "cancelado") return "badge--cancelado";
    if (s === "concluido") return "badge--concluido";
    return "badge--pendente";
  }

  function fmtHora(hora) {
    if (hora == null) return "—";
    if (typeof hora === "string") return hora.length >= 5 ? hora.substring(0, 5) : hora;
    if (hora.hour != null) {
      var h = hora.hour;
      var m = hora.minute;
      return (h < 10 ? "0" : "") + h + ":" + (m < 10 ? "0" : "") + m;
    }
    return String(hora);
  }

  function profNome(id) {
    for (var i = 0; i < profisList.length; i++) {
      if (profisList[i].id === id) return profisList[i].nome;
    }
    return "ID " + id;
  }

  function servNome(id) {
    for (var i = 0; i < servList.length; i++) {
      if (servList[i].id === id) return servList[i].nomeServico;
    }
    return "ID " + id;
  }

  function setSelectOptions(sel, list, getLabel, withEmpty) {
    var cur = sel.value;
    sel.innerHTML = "";
    if (withEmpty) {
      var o0 = document.createElement("option");
      o0.value = "";
      o0.textContent = "Todos";
      sel.appendChild(o0);
    }
    list.forEach(function (item) {
      var o = document.createElement("option");
      o.value = String(item.id);
      o.textContent = getLabel(item);
      sel.appendChild(o);
    });
    if (cur && [].some.call(sel.options, function (x) { return x.value === cur; })) {
      sel.value = cur;
    }
  }

  function switchView(name) {
    var views = document.querySelectorAll(".view");
    for (var i = 0; i < views.length; i++) {
      views[i].classList.remove("view--active");
    }
    var v = $("view-" + name);
    if (v) {
      v.classList.add("view--active");
      var eyebrow = v.getAttribute("data-eyebrow") || "";
      var title = v.getAttribute("data-title") || "";
      $("viewEyebrow").textContent = eyebrow;
      $("viewTitle").textContent = title;
    }
    document.querySelectorAll(".sidebar__nav button").forEach(function (b) {
      b.classList.toggle("is-active", b.getAttribute("data-view") === name);
    });
  }

  var sidebarWired = false;

  function wireSidebar() {
    if (sidebarWired) return;
    sidebarWired = true;
    document.querySelectorAll(".sidebar__nav button").forEach(function (b) {
      b.addEventListener("click", function () {
        var view = b.getAttribute("data-view");
        switchView(view);
        if (view === "dashboard") loadDashboard();
        if (view === "agendamentos") agCarregar();
        if (view === "profissionais") tableProfis();
        if (view === "servicos") tableServs();
        if (view === "bloqueios") {
          setSelectOptions($("nb_prof"), profisList, function (p) { return p.nome; }, false);
          tableBloq();
        }
      });
    });
  }

  function openApp(user) {
    $("login").style.display = "none";
    $("app").classList.add("app--open");
    $("app").style.display = "";
    $("userBox").innerHTML =
      "<strong>" +
      escapeHtml(user.nome) +
      "</strong>" +
      '<span class="sidebar__role">Clínica Oral SG</span>' +
      '<span class="sidebar__sub">Recepção e gestão da agenda</span>';
    wireSidebar();
  }

  function escapeHtml(s) {
    if (!s) return "";
    return String(s)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  async function loadCaches() {
    profisList = (await api("/api/admin/profissionais")) || [];
    servList = (await api("/api/admin/servicos")) || [];
    setSelectOptions(
      $("filtroProf"),
      profisList,
      function (p) {
        return p.nome;
      },
      true
    );
    setSelectOptions(
      $("na_prof"),
      profisList,
      function (p) {
        return p.nome;
      },
      false
    );
    setSelectOptions(
      $("na_serv"),
      servList,
      function (s) {
        return s.nomeServico;
      },
      false
    );
  }

  async function loadDashboard() {
    var m = await api("/api/admin/dashboard");
    var h = "";
    h +=
      '<div class="card-metric"><div class="card-metric__value">' +
      (m.totalAgendamentos != null ? m.totalAgendamentos : "0") +
      "</div><div class=\"card-metric__label\">Compromissos na agenda (total)</div></div>";
    h +=
      '<div class="card-metric"><div class="card-metric__value">' +
      (m.agendamentosDoDia != null ? m.agendamentosDoDia : "0") +
      "</div><div class=\"card-metric__label\">Compromissos para hoje</div></div>";
    $("metrics").innerHTML = h;
  }

  function buildAgTable(rows) {
    if (!rows || !rows.length) {
      return '<p class="empty">Nenhum compromisso encontrado com os filtros selecionados.</p>';
    }
    var t =
      "<table class=\"data\"><thead><tr>" +
      "<th>ID</th><th>Paciente</th><th>Contato</th><th>Profissional</th><th>Serviço</th><th>Data</th><th>Horário</th><th>Situação</th><th>Atualizar</th>" +
      "</tr></thead><tbody>";
    rows.forEach(function (a) {
      var st = a.status || "";
      var stLabel = statusLabel(st);
      t += "<tr>";
      t += "<td>" + a.id + "</td>";
      t += "<td>" + escapeHtml(a.clienteNome) + "</td>";
      t += "<td><small>" + escapeHtml(a.clienteEmail) + "<br/>" + escapeHtml(a.clienteTelefone) + "</small></td>";
      t += "<td>" + escapeHtml(profNome(a.idProfissional)) + "</td>";
      t += "<td>" + escapeHtml(servNome(a.idServico)) + "</td>";
      t += "<td>" + (a.dataAgendamento || "—") + "</td>";
      t += "<td>" + fmtHora(a.horario) + "</td>";
      t +=
        '<td><span class="badge ' +
        badgeClass(st) +
        '">' +
        escapeHtml(stLabel) +
        "</span></td>";
      t += "<td>";
      t += '<select class="js-status" data-id="' + a.id + '" title="Situação do compromisso">';
      ["PENDENTE", "CONFIRMADO", "CANCELADO", "CONCLUIDO"].forEach(function (s) {
        t +=
          "<option value=\"" +
          s +
          '"' +
          (s === String(st).toUpperCase() ? " selected" : "") +
          ">" +
          statusLabel(s) +
          "</option>";
      });
      t += "</select></td>";
      t += "</tr>";
    });
    t += "</tbody></table>";
    return t;
  }

  async function agCarregar() {
    var p = new URLSearchParams();
    var usarTodosPeriodos = $("filtroTodosPeriodos").value === "todos";
    if (!usarTodosPeriodos && $("filtroData").value) p.set("data", $("filtroData").value);
    if ($("filtroProf").value) p.set("idProfissional", $("filtroProf").value);
    if ($("filtroStatus").value) p.set("status", $("filtroStatus").value);
    var q = p.toString();
    var list = await api("/api/agendamentos" + (q ? "?" + q : ""));
    $("tableAgendamentos").innerHTML = buildAgTable(list);
    $("tableAgendamentos").querySelectorAll(".js-status").forEach(function (sel) {
      sel.addEventListener("change", async function () {
        var id = parseInt(sel.getAttribute("data-id"), 10);
        try {
          await api("/api/agendamentos/" + id + "/status", {
            method: "PATCH",
            body: JSON.stringify({ status: sel.value }),
          });
          showToast("Situação do compromisso atualizada.");
          agCarregar();
        } catch (e) {
          showToast(e.message, true);
        }
      });
    });
  }

  function tableProfis() {
    var rows = profisList;
    if (!rows || !rows.length) {
      $("tableProfs").innerHTML = '<p class="empty">Nenhum profissional cadastrado ainda.</p>';
      return;
    }
    var t =
      "<table class=\"data\"><thead><tr><th>ID</th><th>Nome</th><th>Especialidade</th><th>Cadastro</th><th></th></tr></thead><tbody>";
    rows.forEach(function (p) {
      t += "<tr>";
      t += "<td>" + p.id + "</td>";
      t += "<td>" + escapeHtml(p.nome) + "</td>";
      t += "<td>" + escapeHtml(p.especialidade) + "</td>";
      t += "<td>" + escapeHtml(cadastroLabel(p.status)) + "</td>";
      t += "<td>";
      if (p.status === "ATIVO") {
        t +=
          '<button type="button" class="btn btn--ghost btn--small js-inat-prof" data-id="' +
          p.id +
          '">Desativar</button>';
      } else t += "—";
      t += "</td></tr>";
    });
    t += "</tbody></table>";
    $("tableProfs").innerHTML = t;
    $("tableProfs").querySelectorAll(".js-inat-prof").forEach(function (btn) {
      btn.addEventListener("click", async function () {
        if (!confirm("Desativar este profissional na agenda? Ele deixará de aparecer para novos agendamentos.")) return;
        try {
          await api("/api/admin/profissionais/" + btn.getAttribute("data-id"), { method: "DELETE" });
          showToast("Profissional desativado.");
          await loadCaches();
          tableProfis();
        } catch (e) {
          showToast(e.message, true);
        }
      });
    });
  }

  function tableServs() {
    var rows = servList;
    if (!rows || !rows.length) {
      $("tableServ").innerHTML = '<p class="empty">Nenhum serviço cadastrado ainda.</p>';
      return;
    }
    var t =
      "<table class=\"data\"><thead><tr><th>ID</th><th>Serviço</th><th>Duração (min)</th><th>Valor (R$)</th><th>Cadastro</th><th></th></tr></thead><tbody>";
    rows.forEach(function (s) {
      t += "<tr>";
      t += "<td>" + s.id + "</td>";
      t += "<td>" + escapeHtml(s.nomeServico) + "</td>";
      t += "<td>" + s.duracao + "</td>";
      t += "<td>" + (s.valor != null ? s.valor : "—") + "</td>";
      t += "<td>" + escapeHtml(cadastroLabel(s.status)) + "</td>";
      t += "<td>";
      if (s.status === "ATIVO") {
        t +=
          '<button type="button" class="btn btn--ghost btn--small js-inat-serv" data-id="' +
          s.id +
          '">Desativar</button>';
      } else t += "—";
      t += "</td></tr>";
    });
    t += "</tbody></table>";
    $("tableServ").innerHTML = t;
    $("tableServ").querySelectorAll(".js-inat-serv").forEach(function (btn) {
      btn.addEventListener("click", async function () {
        if (!confirm("Desativar este serviço? Ele deixará de ser oferecido em novos agendamentos.")) return;
        try {
          await api("/api/admin/servicos/" + btn.getAttribute("data-id"), { method: "DELETE" });
          showToast("Serviço desativado.");
          await loadCaches();
          tableServs();
        } catch (e) {
          showToast(e.message, true);
        }
      });
    });
  }

  function tableBloq() {
    api("/api/admin/bloqueios").then(function (rows) {
      if (!rows || !rows.length) {
        $("tableBloq").innerHTML = '<p class="empty">Nenhum horário bloqueado no momento.</p>';
        return;
      }
      var t =
        "<table class=\"data\"><thead><tr><th>ID</th><th>Profissional</th><th>Data</th><th>Horário</th><th>Motivo</th><th></th></tr></thead><tbody>";
      rows.forEach(function (b) {
        t += "<tr>";
        t += "<td>" + b.id + "</td>";
        t += "<td>" + escapeHtml(profNome(b.idProfissional)) + "</td>";
        t += "<td>" + (b.data || "—") + "</td>";
        t += "<td>" + fmtHora(b.horario) + "</td>";
        t += "<td>" + escapeHtml(b.motivo) + "</td>";
        t +=
          "<td><button type=\"button\" class=\"btn btn--ghost btn--small js-del-bloq\" data-id=\"" +
          b.id +
          "\">Remover</button></td>";
        t += "</tr>";
      });
      t += "</tbody></table>";
      $("tableBloq").innerHTML = t;
      $("tableBloq").querySelectorAll(".js-del-bloq").forEach(function (btn) {
        btn.addEventListener("click", async function () {
          if (!confirm("Remover este bloqueio da agenda?")) return;
          try {
            await api("/api/admin/bloqueios/" + btn.getAttribute("data-id"), { method: "DELETE" });
            showToast("Bloqueio removido da agenda.");
            tableBloq();
          } catch (e) {
            showToast(e.message, true);
          }
        });
      });
    });
  }

  function todayISO() {
    return new Date().toISOString().slice(0, 10);
  }

  function horaToJson(val) {
    if (!val) return null;
    if (val.length === 5) return val + ":00";
    return val;
  }

  async function init() {
    try {
      var me = await api("/api/auth/me");
      if (me) {
        await loadCaches();
        openApp(me);
        $("filtroData").value = todayISO();
        await loadDashboard();
        switchView("dashboard");
      }
    } catch (e) {
      if (e.code !== 401) console.warn(e);
    }
    if (!$("app").classList.contains("app--open")) {
      showLogin();
    }
    bindFormsOnce();
  }

  function showLogin() {
    $("app").classList.remove("app--open");
    $("app").style.display = "none";
    $("login").style.display = "flex";
  }

  var formsBound = false;

  function bindFormsOnce() {
    if (formsBound) return;
    formsBound = true;

    var fy = $("footerYear");
    if (fy) fy.textContent = String(new Date().getFullYear());

    $("loginForm").addEventListener("submit", async function (ev) {
      ev.preventDefault();
      var err = $("loginError");
      err.classList.remove("login__error--show");
      err.textContent = "";
      try {
        var user = await api("/api/auth/login", {
          method: "POST",
          body: JSON.stringify({ email: $("email").value.trim(), senha: $("senha").value }),
        });
        if (user) {
          await loadCaches();
          openApp(user);
          $("filtroData").value = todayISO();
          await loadDashboard();
          switchView("dashboard");
        }
      } catch (e) {
        err.textContent = e.message || "Não foi possível entrar. Verifique e-mail e senha.";
        err.classList.add("login__error--show");
      }
    });

    $("btnAplicarFiltros").addEventListener("click", function () {
      agCarregar();
    });
    $("filtroTodosPeriodos").addEventListener("change", function () {
      var todos = $("filtroTodosPeriodos").value === "todos";
      $("filtroData").disabled = todos;
      if (!todos && !$("filtroData").value) {
        $("filtroData").value = todayISO();
      }
      agCarregar();
    });
    $("btnNovoAg").addEventListener("click", function () {
      $("panelNovoAg").style.display = "block";
      $("na_data").value = todayISO();
    });
    $("btnCancelNovo").addEventListener("click", function () {
      $("panelNovoAg").style.display = "none";
    });
    $("formNovoAg").addEventListener("submit", async function (ev) {
      ev.preventDefault();
      var body = {
        clienteNome: $("na_nome").value.trim(),
        clienteEmail: $("na_email").value.trim(),
        clienteTelefone: $("na_tel").value.trim(),
        idProfissional: parseInt($("na_prof").value, 10),
        idServico: parseInt($("na_serv").value, 10),
        dataAgendamento: $("na_data").value,
        horario: horaToJson($("na_hora").value),
        observacoes: $("na_obs").value || "",
      };
      try {
        await api("/api/agendamentos", { method: "POST", body: JSON.stringify(body) });
        showToast("Compromisso registrado na agenda.");
        $("panelNovoAg").style.display = "none";
        switchView("agendamentos");
        document.querySelector('.sidebar__nav button[data-view="agendamentos"]').classList.add("is-active");
        agCarregar();
      } catch (e) {
        showToast(e.message, true);
      }
    });
    $("formNovoProf").addEventListener("submit", async function (ev) {
      ev.preventDefault();
      var body = { nome: $("np_nome").value.trim(), especialidade: $("np_esp").value.trim() };
      try {
        await api("/api/admin/profissionais", { method: "POST", body: JSON.stringify(body) });
        showToast("Profissional incluído na equipe.");
        $("np_nome").value = "";
        $("np_esp").value = "";
        await loadCaches();
        tableProfis();
      } catch (e) {
        showToast(e.message, true);
      }
    });
    $("formNovoServ").addEventListener("submit", async function (ev) {
      ev.preventDefault();
      var body = {
        nomeServico: $("ns_nome").value.trim(),
        duracao: parseInt($("ns_dur").value, 10),
        valor: parseFloat(String($("ns_valor").value)),
      };
      try {
        await api("/api/admin/servicos", { method: "POST", body: JSON.stringify(body) });
        showToast("Serviço disponível para novos agendamentos.");
        $("ns_nome").value = "";
        $("ns_dur").value = "";
        $("ns_valor").value = "";
        await loadCaches();
        tableServs();
      } catch (e) {
        showToast(e.message, true);
      }
    });
    $("formNovoBloq").addEventListener("submit", async function (ev) {
      ev.preventDefault();
      var body = {
        idProfissional: parseInt($("nb_prof").value, 10),
        data: $("nb_data").value,
        horario: horaToJson($("nb_hora").value),
        motivo: $("nb_mot").value.trim(),
      };
      try {
        await api("/api/admin/bloqueios", { method: "POST", body: JSON.stringify(body) });
        showToast("Horário bloqueado na agenda.");
        $("nb_mot").value = "";
        tableBloq();
      } catch (e) {
        showToast(e.message, true);
      }
    });

    $("btnLogout").addEventListener("click", async function () {
      try {
        await api("/api/auth/logout", { method: "POST", body: "" });
      } catch (e) {}
      document.location.reload();
    });
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
