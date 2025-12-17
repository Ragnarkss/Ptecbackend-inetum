Feature: Gestión de Usuarios - Buscar Usuario por ID
  Como usuario del sistema
  Quiero buscar un usuario específico por su ID
  Para consultar su información detallada

  Background:
    * url baseUrl
    * header accept = acceptHeader
    * header content-type = contentTypeHeader
    * def responseSchema = read('classpath:resources/schemas/usuarios/getBuscarUsuarioPorId.json')

  @BuscarUsuarioPorId @HappyPath 
  Scenario: Buscar usuario existente por ID
    Given path '/usuarios/0uxuPY0cbmQhpEz1'
    When method GET
    Then status 200
    And match response.nome == '#string'
    And match response.email == '#string'
    And match response.password == '#string'
    And match response.administrador == '#string'
    And match response._id == '#string'
    And match response._id == '0uxuPY0cbmQhpEz1'
  @Validacion-EsquemaRespuesta @HappyPath 
  Scenario: Validar esquema de respuesta contra schema JSON
    Given path '/usuarios/0uxuPY0cbmQhpEz1'
    When method GET
    Then status 200
    And match response == responseSchema

  @BuscarUsuarioValidarCampos @HappyPath 
  Scenario: Buscar usuario y validar todos los campos requeridos
    Given path '/usuarios/0uxuPY0cbmQhpEz1'
    When method GET
    Then status 200
    And match response contains { nome: '#notnull', email: '#notnull', password: '#notnull', administrador: '#notnull', _id: '#notnull' }
    And match response.email == '#regex ^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$'

  @ValidarEstructuraResponse @HappyPath @Positivo
  Scenario: Validar estructura completa del response de usuario
    Given path '/usuarios/0uxuPY0cbmQhpEz1'
    When method GET
    Then status 200
    And match response == { nome: '#string', email: '#string', password: '#string', administrador: '#string', _id: '#string' }

  @IdVacio @UnhappyPath @Negativo
  Scenario: Intentar buscar usuario sin proporcionar ID
    Given path '/usuarios/'
    When method GET
    Then status 200
    And match response.quantidade == '#number'
    And match response.usuarios == '#array'
