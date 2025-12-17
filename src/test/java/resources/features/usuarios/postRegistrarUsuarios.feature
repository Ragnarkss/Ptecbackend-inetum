Feature: Gestión de Usuarios - Registrar Usuario
  Como usuario del sistema
  Quiero registrar un nuevo usuario
  Para permitir el acceso al sistema

  Background:
    * url baseUrl
    * header accept = acceptHeader
    * header content-type = contentTypeHeader
    * def requestBody = read('classpath:resources/request/usuarios/postRegistrarUsuarios.json')
    * def responseSchema = read('classpath:resources/schemas/usuarios/postRegistrarUsuarios.json')

  @RegistrarUsuarioExitoso @HappyPath @RegistrarUsuario
  Scenario: Registrar un nuevo usuario correctamente
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'usuario' + randomNum + '@qa.com.br'
    * def nuevoUsuario = { nome: 'Yair Lozada Aguilar', email: '#(emailUnico)', password: '123456', administrador: 'true' }
    Given path '/usuarios'
    And request nuevoUsuario
    When method POST
    Then status 201
    And match response.message == 'Cadastro realizado com sucesso'
    And match response._id == '#string'
    And match response._id == '#notnull'

  @RegistrarUsuarioAdministrador @HappyPath
  Scenario: Registrar un nuevo usuario administrador
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'admin' + randomNum + '@qa.com.br'
    * def usuarioAdmin = { nome: 'Admin Test', email: '#(emailUnico)', password: 'admin123', administrador: 'true' }
    Given path '/usuarios'
    And request usuarioAdmin
    When method POST
    Then status 201
    And match response == { message: '#string', _id: '#string' }
    And match response.message contains 'sucesso'

  @RegistrarUsuarioNoAdministrador @HappyPath
  Scenario: Registrar un nuevo usuario no administrador
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'user' + randomNum + '@qa.com.br'
    * def usuarioNoAdmin = { nome: 'Usuario Regular', email: '#(emailUnico)', password: 'user123', administrador: 'false' }
    Given path '/usuarios'
    And request usuarioNoAdmin
    When method POST
    Then status 201
    And match response.message == 'Cadastro realizado com sucesso'
    And match response._id == '#string'

  @ValidarEsquemaRespuesta @HappyPath @Validacion-EsquemaRespuesta
  Scenario: Validar esquema de respuesta exitosa contra schema JSON
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'schema' + randomNum + '@qa.com.br'
    * def usuarioNuevo = { nome: 'Test Schema', email: '#(emailUnico)', password: 'test123', administrador: 'true' }
    Given path '/usuarios'
    And request usuarioNuevo
    When method POST
    Then status 201
    And match response == responseSchema

  @EmailDuplicado @UnhappyPath 
  Scenario: Intentar registrar usuario con email ya existente
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'duplicado' + randomNum + '@qa.com.br'
    * def primerUsuario = { nome: 'Usuario Unico', email: '#(emailUnico)', password: '123456', administrador: 'true' }
    Given path '/usuarios'
    And request primerUsuario
    When method POST
    Then status 201
    * def emailDuplicado = primerUsuario.email
    * def segundoUsuario = 
    """
    {
      "nome": "Otro Usuario",
      "email": "#(emailDuplicado)",
      "password": "654321",
      "administrador": "false"
    }
    """
    Given path '/usuarios'
    And request segundoUsuario
    When method POST
    Then status 400
    And match response.message == 'Este email já está sendo usado'

  @CamposRequeridos @UnhappyPath 
  Scenario: Intentar registrar usuario sin email
    * def usuarioSinEmail = 
    """
    {
      "nome": "Usuario Sin Email",
      "password": "123456",
      "administrador": "true"
    }
    """
    Given path '/usuarios'
    And request usuarioSinEmail
    When method POST
    Then status 400
    And match response.email == 'email é obrigatório'

  @CamposRequeridos @UnhappyPath
  Scenario: Intentar registrar usuario sin password
    * def usuarioSinPassword = 
    """
    {
      "nome": "Usuario Sin Password",
      "email": "sinPassword@test.com",
      "administrador": "true"
    }
    """
    Given path '/usuarios'
    And request usuarioSinPassword
    When method POST
    Then status 400
    And match response.password == 'password é obrigatório'

  @EmailInvalido @UnhappyPath
  Scenario: Intentar registrar usuario con formato de email inválido
    * def usuarioEmailInvalido = 
    """
    {
      "nome": "Usuario Email Invalido",
      "email": "emailinvalido",
      "password": "123456",
      "administrador": "true"
    }
    """
    Given path '/usuarios'
    And request usuarioEmailInvalido
    When method POST
    Then status 400
    And match response.email == 'email deve ser um email válido'

  @CuerpoVacio @UnhappyPath 
  Scenario: Intentar registrar usuario con body vacío
    Given path '/usuarios'
    And request {}
    When method POST
    Then status 400
