# Agzos Admin Mobile

Aplicativo Android nativo para gerenciar o painel administrativo da extensão do Chrome Agzos Agency.

## Stack

- **Linguagem**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Arquitetura**: MVVM + Clean Architecture
- **DI**: Hilt
- **Networking**: Retrofit + OkHttp
- **Persistência local**: DataStore Preferences
- **Navegação**: Navigation Compose

## Telas

| Tela | Descrição |
|------|-----------|
| Login | Autenticação com email/senha + token Bearer |
| Dashboard | Cards de estatísticas + ações rápidas |
| Templates | CRUD completo de templates de atalhos |
| Feature Flags | Toggle de funcionalidades em tempo real |
| Versões | Histórico + publicação de novas versões |
| Notificações | Envio broadcast + histórico |
| Links Úteis | CRUD de categorias e links |

## Design

- Tema escuro total: preto/cinza/roxo (paleta Agzos)
- Material You / Material 3
- Bottom navigation bar
- Otimizado para toque mobile

## Configuração

1. Clone o repositório
2. Abra o projeto `agzos-admin-mobile/` no Android Studio
3. O app conecta automaticamente em `https://agzosagency.com.br/api/`
4. Faça login com suas credenciais de administrador

## Estrutura

```
app/src/main/java/com/agzos/admin/
├── data/
│   ├── api/           # Retrofit service + modelos
│   ├── local/         # DataStore (token/prefs)
│   └── repository/    # Repositórios por domínio
├── di/                # Módulo Hilt
├── ui/
│   ├── components/    # Componentes reutilizáveis
│   ├── navigation/    # Navegação central
│   ├── screens/       # Telas por feature
│   └── theme/         # Cores, tipografia, tema
└── viewmodel/         # ViewModels por feature
```
