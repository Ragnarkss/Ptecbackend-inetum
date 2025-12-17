Feature: Gestión de Usuarios - Listar Usuarios
  Como usuario del sistema
  Quiero obtener una lista de todos los usuarios
  Para consultar la información de usuarios registrados

  Background:
    * url baseUrl
    * header accept = acceptHeader
    * header content-type = contentTypeHeader
    * def responseBody = read('classpath:resources/response/usuarios/geListarUsuarios.json')
    * def responseSchema = read('classpath:resources/schemas/usuarios/geListarUsuarios.json')

  @ListarTodosLosUsuarios @HappyPath
  Scenario: Obtener lista de todos los usuarios registrados
    Given path '/usuarios'
    When method GET
    Then status 200
    And match response.quantidade == '#number'
    And match response.usuarios == '#array'
    And match each response.usuarios == { nome: '#string', email: '#string', password: '#string', administrador: '#string', _id: '#string' }

  @ListarUsuariosPorParametros @HappyPath
  Scenario: Obtener lista de usuarios filtrando por parámetros válidos
    * def randomNum = Math.floor(Math.random() * 1000000)
    * def emailUnico = 'userlist' + randomNum + '@qa.com.br'
    * def nuevoUsuario = { nome: 'Yair Lozada Aguilar', email: '#(emailUnico)', password: '123456', administrador: 'true' }
    Given path '/usuarios'
    And request nuevoUsuario
    When method POST
    Then status 201
    * def userId = response._id
    Given path '/usuarios'
    And param _id = userId
    And param nome = 'Yair Lozada Aguilar'
    And param email = emailUnico
    And param administrador = 'true'
    When method GET
    Then status 200
    And match response.quantidade == '#number'
    And match response.usuarios == '#array'
    * def primeiroUsuario = response.usuarios[0]
    And match primeiroUsuario.nome == 'Yair Lozada Aguilar'
    And match primeiroUsuario.email == emailUnico
    And match primeiroUsuario._id == userId

  @ValidarEstructuraResponse @HappyPath
  Scenario: Validar estructura completa del response exitoso
    Given path '/usuarios'
    When method GET
    Then status 200
    And match response == { quantidade: '#number', usuarios: '#array' }
    And assert response.usuarios.length >= 0

  @Validacion-EsquemaRespuesta @HappyPath
  Scenario: Validar esquema de respuesta contra schema JSON
    Given path '/usuarios'
    When method GET
    Then status 200
    And match response == responseSchema

  @UsuarioNoExiste @UnhappyPath
  Scenario: Buscar usuario con ID inexistente
    Given path '/usuarios'
    And param _id = 'IdInexistente123456789'
    When method GET
    Then status 200
    And match response.quantidade == 0
    And match response.usuarios == []

