Feature: Gestión de Usuarios - Actualizar Usuario
  Como usuario del sistema
  Quiero actualizar la información de un usuario existente
  Para mantener los datos actualizados

  Background:
    * url baseUrl
    * header accept = acceptHeader
    * header content-type = contentTypeHeader
    * def responseSchema = read('classpath:resources/schemas/usuarios/putActualizarUsuario.json')

  @ActualizarUsuarioExitoso @HappyPath 
  Scenario: Actualizar usuario existente correctamente
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'userupdate' + randomNum + '@qa.com.br'
    * def nuevoUsuario = { nome: 'Usuario Original', email: '#(emailUnico)', password: '123456', administrador: 'false' }
    Given path '/usuarios'
    And request nuevoUsuario
    When method POST
    Then status 201
    * def userId = response._id
    * def usuarioActualizado = { nome: 'Usuario Actualizado', email: '#(emailUnico)', password: 'newpass123', administrador: 'true' }
    Given path '/usuarios/' + userId
    And request usuarioActualizado
    When method PUT
    Then status 200
    And match response.message == 'Registro alterado com sucesso'

  @ValidarEsquemaRespuesta @HappyPath
  Scenario: Validar esquema de respuesta exitosa contra schema JSON
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'schema' + randomNum + '@qa.com.br'
    * def usuario = { nome: 'Schema Test', email: '#(emailUnico)', password: 'test123', administrador: 'false' }
    Given path '/usuarios'
    And request usuario
    When method POST
    Then status 201
    * def userId = response._id
    * def usuarioActualizado = { nome: 'Schema Updated', email: '#(emailUnico)', password: 'updated123', administrador: 'true' }
    Given path '/usuarios/' + userId
    And request usuarioActualizado
    When method PUT
    Then status 200
    And match response == responseSchema

  @UsuarioNoEncontrado @UnhappyPath 
  Scenario: Intentar actualizar usuario con ID inexistente
    * def datosActualizacion = { nome: 'Usuario Inexistente', email: 'noexiste@qa.com.br', password: 'pass123', administrador: 'false' }
    Given path '/usuarios/IdInexistenteXYZ999'
    And request datosActualizacion
    When method PUT
    Then status 201
    And match response.message == 'Cadastro realizado com sucesso'

  @CamposRequeridos @UnhappyPath @Negativo
  Scenario: Intentar actualizar usuario sin email
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'sinEmail' + randomNum + '@qa.com.br'
    * def usuario = { nome: 'Usuario Test', email: '#(emailUnico)', password: 'pass123', administrador: 'false' }
    Given path '/usuarios'
    And request usuario
    When method POST
    Then status 201
    * def userId = response._id
    * def datosIncompletos = { nome: 'Usuario Test', password: 'pass123', administrador: 'false' }
    Given path '/usuarios/' + userId
    And request datosIncompletos
    When method PUT
    Then status 400
    And match response.email == 'email é obrigatório'

  @EmailInvalido @UnhappyPath @Negativo
  Scenario: Intentar actualizar usuario con formato de email inválido
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'emailInvalido' + randomNum + '@qa.com.br'
    * def usuario = { nome: 'Usuario Test', email: '#(emailUnico)', password: 'pass123', administrador: 'false' }
    Given path '/usuarios'
    And request usuario
    When method POST
    Then status 201
    * def userId = response._id
    * def datosInvalidos = { nome: 'Usuario Test', email: 'emailinvalido', password: 'pass123', administrador: 'false' }
    Given path '/usuarios/' + userId
    And request datosInvalidos
    When method PUT
    Then status 400
    And match response.email == 'email deve ser um email válido'
