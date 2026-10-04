# Guia Completo do Frontend (Compose Multiplatform)

Este projeto utiliza **Compose Multiplatform (KMP)**. Isso significa que escrevemos toda a lógica e as interfaces visuais em **Kotlin**, e o código compila nativamente tanto para **Desktop (Windows/macOS/Linux)** quanto para **Mobile (Android)**.

---

## 1. Estrutura de Diretórios

* **`shared/src/commonMain/kotlin/`**: O coração do projeto. **Mais de 95% do código fica aqui**. Tudo o que é desenvolvido nesta pasta é compartilhado entre Android e Desktop.
* **`desktopApp/`**: Ponto de entrada para computadores (`main.kt`). Cria a janela do sistema operacional e invoca a função `App()`.
* **`androidApp/`**: Ponto de entrada mobile (`MainActivity.kt`). Gerencia o ciclo de vida do Android e renderiza a mesma função `App()`.

---

## 2. Divisão da Pasta `shared/src/commonMain/kotlin`

Dentro do pacote principal, o código é dividido por responsabilidade:

* **`theme/` (Identidade Visual / Material 3)**
    * `Color.kt`: Paleta de cores centralizada (tons primários, secundários, fundos e erros). Não utilize códigos hexadecimais soltos nas telas.
    * `Type.kt`: Tipografia do sistema (títulos, subtítulos, textos de botões e legendas).
    * `Shape.kt`: Padrões de arredondamento de bordas para botões, caixas e cartões.
    * `Theme.kt`: O componente `@Composable AppTheme`, que engloba a interface para disponibilizar cores e tipografia via `MaterialTheme.colorScheme` e `MaterialTheme.typography`.

* **`components/` (Componentes Reutilizáveis)**
    * Elementos visuais genéricos sem lógica de negócio (*State Hoisting*). Eles recebem dados por parâmetro e devolvem ações via callbacks:
    * `BotaoPrimario.kt`: Botão customizado com suporte nativo a estado de loading (`CircularProgressIndicator`) e desativação.
    * `CampoTexto.kt`: Campo de entrada (`OutlinedTextField`) com validação visual de erros e suporte a campos de senha.
    * `CardSimples.kt`: Cartão com elevação e cantos padronizados para agrupar conteúdos.

* **`navigation/` (Rotas e Fluxo de Telas)**
    * `Rotas.kt`: Contratos de navegação usando `sealed class` (ex.: `Rota.Login`, `Rota.Home`), prevenindo erros de digitação.
    * `NavGraph.kt`: Gerencia a pilha de telas e a alternância de visões da aplicação.

* **`screens/` (Telas da Aplicação)**
    * Subpastas dedicadas a cada tela (ex.: `screens/login/`, `screens/home/`).
    * Concentram a montagem do layout utilizando os componentes da pasta `components/`.

* **`App.kt` e `Platform.kt`**
    * `App.kt`: O Composable raiz carregado por todas as plataformas.
    * `Platform.kt`: Declarações `expect`/`actual` para identificar em qual plataforma o aplicativo está executando, caso seja necessário algum comportamento específico.

---

## 3. Conceitos Fundamentais do Compose

* **Recomposição (*Recomposition*)**: O Compose redesenha na tela apenas os elementos cujos dados foram alterados, economizando processamento.
* **`remember { mutableStateOf(...) }`**: Como as funções da tela rodam repetidamente na recomposição, variáveis normais são reiniciadas. O `remember` mantém o valor em memória entre um redesenho e outro.
* **`Modifier`**: O mecanismo de estilização do Compose (tamanhos, margens, alinhamentos e cliques). A ordem de encadeamento importa: `.padding().clickable()` tem efeito diferente de `.clickable().padding()`.

---

## 4. Responsividade (Mobile vs. Desktop)

Não duplicamos telas para atender celular e computador. Ajustamos o comportamento do layout no mesmo Composable:

* **Contenção de Largura**: No Desktop, formulários e cards não devem ocupar a tela inteira. Usamos `Modifier.widthIn(max = 420.dp)` para limitar a largura no monitor enquanto preenche a tela no celular.
* **Breakpoints com `BoxWithConstraints`**: Para telas com largura superior a `600.dp`, adotamos divisão em duas colunas (estilo mestre-detalhe); abaixo disso, usamos coluna única para mobile.

---

## 5. Comunicação com a API (Backend Spring Boot)

* **Biblioteca**: Utilizamos o **Ktor Client** com `kotlinx.serialization` para consumir JSON assincronamente.
* **Endereços de Conexão com o Backend (`localhost:8081`)**:
    * **Desktop**: Utiliza `http://localhost:8081`.
    * **Emulador Android**: `localhost` aponta para o próprio emulador. Para acessar a máquina local, utilize obrigatoriamente **`http://10.0.2.2:8081`**.
    * **Celular Físico via USB**: Utilize o IP da sua máquina na rede local (ex.: `http://192.168.x.x:8081`).

---

## 6. Como Executar o Projeto

Certifique-se de estar na pasta `frontend/`:

### Executando no Desktop (Mais rápido para desenvolver telas)
```powershell
.\gradlew.bat :desktopApp:run