Feature: Gestión de Usuarios - Eliminar Usuario
  Como usuario del sistema
  Quiero eliminar un usuario por su ID
  Para mantener actualizada la base de datos

  Background:
    * url baseUrl
    * header accept = acceptHeader
    * header content-type = contentTypeHeader
    * def responseSchema = read('classpath:resources/schemas/usuarios/deleteEliminarUsuario.json')

  @EliminarUsuarioExitoso @HappyPath 
  Scenario: Eliminar usuario existente correctamente
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'usuariodelete' + randomNum + '@qa.com.br'
    * def nuevoUsuario = { nome: 'Usuario Para Eliminar', email: '#(emailUnico)', password: '123456', administrador: 'false' }
    Given path '/usuarios'
    And request nuevoUsuario
    When method POST
    Then status 201
    * def userId = response._id
    Given path '/usuarios/' + userId
    When method DELETE
    Then status 200
    And match response.message == 'Registro excluído com sucesso'

  @EliminarUsuarioValidarMensaje @HappyPath 
  Scenario: Eliminar usuario y validar mensaje de éxito
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'userdel' + randomNum + '@qa.com.br'
    * def usuario = { nome: 'Test Delete', email: '#(emailUnico)', password: 'test123', administrador: 'false' }
    Given path '/usuarios'
    And request usuario
    When method POST
    Then status 201
    * def userId = response._id
    Given path '/usuarios/' + userId
    When method DELETE
    Then status 200
    And match response == { message: '#string' }
    And match response.message contains 'sucesso'

  @ValidarEsquemaRespuesta @HappyPath @Validacion-EsquemaRespuesta
  Scenario: Validar esquema de respuesta exitosa contra schema JSON
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'schema' + randomNum + '@qa.com.br'
    * def usuario = { nome: 'Schema Test', email: '#(emailUnico)', password: 'test123', administrador: 'false' }
    Given path '/usuarios'
    And request usuario
    When method POST
    Then status 201
    * def userId = response._id
    Given path '/usuarios/' + userId
    When method DELETE
    Then status 200
    And match response == responseSchema

  @UsuarioNoEncontrado @UnhappyPath 
  Scenario: Intentar eliminar usuario con ID inexistente
    Given path '/usuarios/IdInexistenteXYZ999'
    When method DELETE
    Then status 200
    And match response.message == 'Nenhum registro excluído'

  @UsuarioConCarrito @UnhappyPath 
  Scenario: Intentar eliminar usuario que tiene un carrito asociado
    Given path '/usuarios/0uxuPY0cbmQhpEz1'
    When method DELETE
    Then status 400
    And match response.message == 'Não é permitido excluir usuário com carrinho cadastrado'
    And match response.idCarrinho == '#string'

  @IdInvalido @UnhappyPath 
  Scenario: Intentar eliminar usuario con ID en formato inválido
    Given path '/usuarios/123'
    When method DELETE
    Then status 200
    And match response.message == 'Nenhum registro excluído'

  @VerificarEliminacion @HappyPath @Positivo
  Scenario: Verificar que usuario eliminado ya no existe
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'verify' + randomNum + '@qa.com.br'
    * def usuario = { nome: 'Usuario Verificar', email: '#(emailUnico)', password: '123456', administrador: 'false' }
    Given path '/usuarios'
    And request usuario
    When method POST
    Then status 201
    * def userId = response._id
    Given path '/usuarios/' + userId
    When method DELETE
    Then status 200
    Given path '/usuarios/' + userId
    When method GET
    Then status 400
    And match response.message == 'Usuário não encontrado'
