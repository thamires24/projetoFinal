# Caminhos antigos e novos para substituição
$replacements = @{
    'components/cadastroAluno'           = 'components/CadastroAluno'
    'components/cadastroIngredientes'    = 'components/CadastroIngredientes'
    'components/compCadastroAluno'       = 'components/CompCadastroAluno'
    'components/compCadastroIngredientes'= 'components/CompCadastroIngredientes'
    'components/compConfigJogo'          = 'components/CompConfigJogo'
    'components/compReceitas'            = 'components/CompReceitas'
    'components/compResultados'          = 'components/CompResultados'
    'components/menuProfessor'           = 'components/MenuProfessor'
    'components/inputCampo'              = 'components/InputCampo'
    'pages/cadastroAluno'                = 'pages/CadastroAluno'
    'pages/homeProfessor'                = 'pages/HomeProfessor'
    'pages/loadingPage'                  = 'pages/LoadingPage'
    'pages/login'                        = 'pages/Login'
    'context/themeContext'               = 'context/ThemeContext'
    'Cadastroaluno'                      = 'CadastroAluno'
    'Cadastroingredientes'               = 'CadastroIngredientes'
    'Compcadastroaluno'                  = 'CompCadastroAluno'
    'Compcadastroingredientes'           = 'CompCadastroIngredientes'
    'Compconfigjogo'                     = 'CompConfigJogo'
    'Compreceitas'                       = 'CompReceitas'
    'Compresultados'                     = 'CompResultados'
    'Menuprofessor'                      = 'MenuProfessor'
    'Inputcampo'                         = 'InputCampo'
    'Homeprofessor'                      = 'HomeProfessor'
    'Loadingpage'                        = 'LoadingPage'
    'Loginform'                          = 'LoginForm'
    'Recuperarsenha'                     = 'RecuperarSenha'
    'Themecontext'                       = 'ThemeContext'
}

# Procura todos os arquivos de código-fonte
Get-ChildItem -Path .\src -Recurse -Include *.js,*.jsx,*.ts,*.tsx | ForEach-Object {
    $file = $_.FullName
    $content = Get-Content $file -Raw

    foreach ($old in $replacements.Keys) {
        $new = $replacements[$old]
        $content = $content -replace $old, $new
    }

    Set-Content $file $content
}

# Corrige exports default para PascalCase (opcional, só se necessário)
Get-ChildItem -Path .\src -Recurse -Include *.js,*.jsx,*.ts,*.tsx | ForEach-Object {
    $file = $_.FullName
    $content = Get-Content $file -Raw
    # Exemplo: export default cadastroAluno => export default CadastroAluno
    $content = $content -replace 'export default cadastroAluno', 'export default CadastroAluno'
    $content = $content -replace 'export default cadastroIngredientes', 'export default CadastroIngredientes'
    $content = $content -replace 'export default compCadastroAluno', 'export default CompCadastroAluno'
    $content = $content -replace 'export default compCadastroIngredientes', 'export default CompCadastroIngredientes'
    $content = $content -replace 'export default compConfigJogo', 'export default CompConfigJogo'
    $content = $content -replace 'export default compReceitas', 'export default CompReceitas'
    $content = $content -replace 'export default compResultados', 'export default CompResultados'
    $content = $content -replace 'export default menuProfessor', 'export default MenuProfessor'
    $content = $content -replace 'export default inputCampo', 'export default InputCampo'
    $content = $content -replace 'export default homeProfessor', 'export default HomeProfessor'
    $content = $content -replace 'export default loadingPage', 'export default LoadingPage'
    $content = $content -replace 'export default login', 'export default Login'
    $content = $content -replace 'export default loginForm', 'export default LoginForm'
    $content = $content -replace 'export default recuperarSenha', 'export default RecuperarSenha'
    $content = $content -replace 'export default themeContext', 'export default ThemeContext'
    Set-Content $file $content
}