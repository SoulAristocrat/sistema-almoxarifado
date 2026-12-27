// Dados de exemplo dos insumos
const insumos = [
    { nome: "Açúcar", quantidadeAtual: 120, unidadeMedida: "KG" },
    { nome: "Água", quantidadeAtual: 300, unidadeMedida: "L" },
    { nome: "Garrafas", quantidadeAtual: 500, unidadeMedida: "UN" },
    { nome: "Leite", quantidadeAtual: 80, unidadeMedida: "L" },
];

// Elementos da lista de insumos
const lista = document.querySelector("#lista");
const busca = document.querySelector("#busca");

// Elementos do login
const formLogin = document.querySelector("#form-login");
const campoLogin = document.querySelector("#login");
const campoSenha = document.querySelector("#senha");
const mensagemLogin = document.querySelector("#mensagem-login");

// Telas
const telaLogin = document.querySelector("#tela-login");
const sistema = document.querySelector("#sistema");

// Abas
const abaConsumo = document.querySelector("#aba-consumo");
const abaInsumos = document.querySelector("#aba-insumos");

// Botões de navegação
const botaoConsumo = document.querySelector("#abrir-consumo");
const botaoInsumos = document.querySelector("#abrir-insumos");
const botaoSair = document.querySelector("#sair");

// Token de autenticação
let token = "";

// Exibir insumos
function mostrarInsumos(itens) {
    lista.replaceChildren();

    if (itens.length === 0) {
        const mensagem = document.createElement("li");
        mensagem.textContent = "Nenhum insumo encontrado";
        lista.appendChild(mensagem);

        return;
    }

    for (const insumo of itens) {
        const item = document.createElement("li");

        item.textContent =
            `${insumo.quantidadeAtual} ${insumo.unidadeMedida} - ${insumo.nome}`;

        lista.appendChild(item);
    }
}

// Pesquisa de insumos
busca.addEventListener("input", function () {
    const termo = busca.value.trim().toLowerCase();

    const filtrados = insumos.filter(function (insumo) {
        return insumo.nome.toLowerCase().includes(termo);
    });

    mostrarInsumos(filtrados);
});

// Login
formLogin.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    mensagemLogin.textContent = "";

    try {
        const resposta = await fetch("http://localhost:8080/api/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                login: campoLogin.value,
                senha: campoSenha.value
            })
        });

        if (!resposta.ok) {
            mensagemLogin.textContent = "Login ou senha inválidos.";
            return;
        }

        const dados = await resposta.json();

        token = dados.token;

        // Esconde o login e mostra o sistema
        telaLogin.hidden = true;
        sistema.hidden = false;

        // Abre a aba de consumo
        abaConsumo.hidden = false;
        abaInsumos.hidden = true;

        mensagemLogin.textContent = "";
        campoSenha.value = "";

    } catch (erro) {
        mensagemLogin.textContent = "Erro ao conectar com a API.";
        console.error(erro);
    }
});

// Abrir aba de consumo
botaoConsumo.addEventListener("click", function () {
    abaConsumo.hidden = false;
    abaInsumos.hidden = true;
});

// Abrir aba de insumos
botaoInsumos.addEventListener("click", function () {
    abaConsumo.hidden = true;
    abaInsumos.hidden = false;
});

// Sair do sistema
botaoSair.addEventListener("click", function () {
    token = "";

    sistema.hidden = true;
    telaLogin.hidden = false;

    abaConsumo.hidden = false;
    abaInsumos.hidden = true;

    formLogin.reset();
    busca.value = "";
    mensagemLogin.textContent = "";

    mostrarInsumos(insumos);
});

// Exibição inicial dos insumos de exemplo
mostrarInsumos(insumos);