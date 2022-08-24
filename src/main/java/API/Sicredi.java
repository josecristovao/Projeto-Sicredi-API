package API;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;
@FixMethodOrder(MethodSorters.NAME_ASCENDING)

public class Sicredi {
	
	@Test
	public void A_verificaoCPFComRestricao() {
	given()
	.when()
		.get("http://localhost:8080/api/v1/restricoes/97093236014")
	.then()
		.log().all()
		.statusCode(200)
		.body(is("{\"mensagem\":\"O CPF 97093236014 tem problema\"}"));
		System.out.println("Deveria apresentar a seguinte mensage: O CPF 97093236014 possui restrição");
	}
	
	@Test public void B_verificaoCPFSemRestricao() {
		given()
		.when()
			.get("http://localhost:8080/api/v1/restricoes/17822386034")
		.then()
			.log().all()
			.statusCode(204)
			.body(is("")); // campo vazio devido que não existe registro para esse CPF
		System.out.println(" O CPF Não possui restrição");
	}
	
	@Test
	public void C_criarSimulacaoComSucesso() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 15656430294,\"email\": \"sicredi@email.com\",\"valor\": 3000,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(201)
			.body(containsString("\"nome\":\"Teste Sicredi\",\"cpf\":\"15656430294\",\"email\":\"sicredi@email.com\",\"valor\":3000,\"parcelas\":3,\"seguro\":true"));
			System.out.println("Simulação Cadastrada com Sucesso, e os dados inseridos como retorno OK");
	}
	
	
	@Test
	public void D_criarSimulacaoComCamposObrigatoriosVaziosMenosSeguro() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{ \"seguro\": true }")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(400);
			System.out.println("Sistema apresenta erro,   \"parcelas\": \"Parcelas não pode ser vazio\",\r\n"
					+ "        \"cpf\": \"CPF não pode ser vazio\",\r\n"
					+ "        \"valor\": \"Valor não pode ser vazio\",\r\n"
					+ "        \"nome\": \"Nome não pode ser vazio\",\r\n"
					+ "        \"email\": \"E-mail não deve ser vazio\"");
			
	
	
	}
	
	@Test
	public void E_criarSimulacaoComCamposObrigatoriosVaziosIncluindoSeguro() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"cpf\": 15656430292 } ")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(500)
			.body(containsString(""));
			System.out.println("Quando o campo Seguro não é preenchido, ele não mostra os campos que estão em branco" + "{\"timestamp\":\"2022-03-06T12:38:22.363+0000\",\"status\":500,\"error\":\"Internal Server Error\",\"message\":\"ModelMapper mapping errors:\\r\\n\\r\\n1) Error mapping br.com.sicredi.simulacao.dto.SimulacaoDTO to br.com.sicredi.simulacao.entity.Simulacao\\r\\n\\r\\n1 error\",\"path\":\"/api/v1/simulacoes/\"}");
	}
	
	@Test
	public void F_criarSimulacaoComPreenchimentoEmailInvalido() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 29955533322,\"email\": \"sicredi\",\"valor\": 2000,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(400);
			System.out.println("Mensagem de erro se alterna entre: não é um endereço de e-mail e email\":\"E-mail deve ser um e-mail válido ");
			
	}
	
	@Test
	public void G_criarSimulacaoComCpfIComMenosCaracteres() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 999999923,\"email\": \"sicredi@email.com\",\"valor\": 2000,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(201)
			.body(containsString("\"nome\":\"Teste Sicredi\",\"cpf\":\"999999923\",\"email\":\"sicredi@email.com\",\"valor\":2000,\"parcelas\":3,\"seguro\":true}"));
			System.out.println("Deveria apresentar mensagem de erro, CPF com menos de 11 dígitos e status code de erro 400 e não criar registro");
	}
	
	@Test
	public void H_criarSimulacaoComCpfIPossuindoLetras() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": mmmmmmmmmmm,\"email\": \"sicredi@email.com\",\"valor\": 2000,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(400);
			System.out.println("Deveria apresentar mensagem de erro "); // não cria registro porem ocupada um id, quando é criado uma nova simulação é pulada uma id
	}
	
	@Test
	public void I_criarSimulacaoComValorSuperiorAoLimite() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 999999111,\"email\": \"sicredi@email.com\",\"valor\": 40000.1,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(400)
			.body(containsString("{\"erros\":{\"valor\":\"Valor deve ser menor ou igual a R$ 40.000\"}}"));
			System.out.println("Apresenta mensagem de erro, Valor deve ser menor ou igual a R$ 40.000");
	}
	
	@Test
	public void J_criarSimulacaoComValorInferiorAoLimite() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 16666666611,\"email\": \"sicredi@email.com\",\"valor\": -10,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(201)
			.body(containsString("\"nome\":\"Teste Sicredi\",\"cpf\":\"16666666611\",\"email\":\"sicredi@email.com\",\"valor\":-10,\"parcelas\":3,\"seguro\":true}"));
			System.out.println("Deveria apresentar mensagem de erro, valor inferior ao permitido");
	}
	
	@Test
	public void K_criarSimulacaoComParcelaInferiorAoLimite() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 66666666665,\"email\": \"sicredi@email.com\",\"valor\": 2000,\"parcelas\": 1,\"seguro\": true }")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(400)
			.body(containsString("{\"erros\":{\"parcelas\":\"Parcelas deve ser igual ou maior que 2\"}}"));
			System.out.println("Apresenta mensagem de erro, Parcelas deve ser igual ou maior que 2");
	}
	
	@Test
	public void L_criarSimulacaoComParcelaSuperiorAoLimite() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 66666666511,\"email\": \"sicredi@email.com\",\"valor\": 2000,\"parcelas\": 49,\"seguro\": true }")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(201);
			//.body(containsString("{\"erros\":{\"parcelas\":\"Parcelas deve ser igual ou maior que 2\"}}"));
			System.out.println("Deveria apresentar mensagem de erro,Quantidade de  parcelas superior ao permitido");
	}

	@Test
	public void M_criarSimulacaoComCpfDuplicado() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Alvaro\",\"cpf\": 17822386034,\"email\": \"joese@email.com\",\"valor\": 5000,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.post("http://localhost:8080/api/v1/simulacoes/")
		.then()
			.log().all()
			.statusCode(400)
			.body(is("{\"mensagem\":\"CPF duplicado\"}"));
			System.out.println("Não foi possível criar simulação devido que  o CPF está duplicado"); // MSG DIFERENTE DA REGRA DE NEGOCIO CPF já existente E STATUS CODE 409
	}
	
	@Test
	public void N_alterarSimulacaoComSucesso() { // OBSERVAÇÃO VALOR 
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi NovoRSSS\",\"cpf\": 66666666511,\"email\": \"sicredinovoRS@email.com\",\"valor\": 2000 ,\"parcelas\": 10,\"seguro\": true }")
		.when()
			.put("http://localhost:8080/api/v1/simulacoes/66666666511")
		.then()
			.log().all()
			.statusCode(200)
			.body(containsString("\"nome\":\"Teste Sicredi NovoRSSS\",\"cpf\":\"66666666511\",\"email\":\"sicredinovoRS@email.com\",\"valor\":2000.00,\"parcelas\":10,\"seguro\":true"));
			System.out.println("Simulação Alterada com sucesso"); // O CAMPO VALOR NÃO ESTÁ SENDO POSSÍVEL ALTERAR
	}

	@Test
	public void O_alterarSimulacaoComCpfNaoEncontrado() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi \",\"cpf\": 12345678933,\"email\": \"x@email.com\",\"valor\": 2000,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.put("http://localhost:8080/api/v1/simulacoes/12345678933")
		.then()
			.log().all()
			.statusCode(404)
			.body(containsString("{\"mensagem\":\"CPF 12345678933 não encontrado\"}"));
			System.out.println("Não foi possível alterar a simulação, o CPF não foi encontrado"); // MSG DIFERENTE DA REGRA NEGOCIAL
	}
	
	@Test
	public void P_alterarSimulacaoComEmailInvalido() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi \",\"cpf\": 66666666511,\"email\": \"sicredi\",\"valor\": 2000,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.put("http://localhost:8080/api/v1/simulacoes/66666666511")
		.then()
			.log().all()
			.statusCode(400);
		System.out.println("Mensagem de erro se alterna entre não é um endereço de e-mail e email\":\"E-mail deve ser um e-mail válido ");
		
	}
	
	@Test
	public void Q_alterarSimulacaoComParcelaSuperiorAoLimitePermitido() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 66666666511,\"email\": \"sicredi@email.com\",\"valor\": 2000,\"parcelas\": 49,\"seguro\": true }")
		.when()
			.put("http://localhost:8080/api/v1/simulacoes/66666666511")
		.then()
			.log().all()
			.statusCode(200);
			System.out.println("Não deveria permitir a alteração e apresentar mensagem de erro quantidade de parcelas superior ao permitido");
	}
	@Test
	public void R_alterarSimulacaoComParcelaInferiorAoLimitePermitido() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 66666666511,\"email\": \"sicredi@email.com\",\"valor\": 2000,\"parcelas\": 1,\"seguro\": true }")
		.when()
			.put("http://localhost:8080/api/v1/simulacoes/66666666511")
		.then()
			.log().all()
			.statusCode(400)
			.body(containsString("{\"erros\":{\"parcelas\":\"Parcelas deve ser igual ou maior que 2\"}}"));
	}
	@Test
	public void S_AlterarSimulacaoComValorInferiorAoLimite() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 66666666511,\"email\": \"sicredi@email.com\",\"valor\": 5,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.put("http://localhost:8080/api/v1/simulacoes/66666666511")
		.then()
			.log().all()
			.statusCode(200);
			System.out.println("Deveria apresentar mensagem de erro, valor inferior ao limite");
	}
	
	@Test
	public void T_AlterarSimulacaoComValorSuperiorAoLimite() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 17822386034,\"email\": \"sicredi@email.com\",\"valor\": 20000.00,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.put("http://localhost:8080/api/v1/simulacoes/17822386034")
		.then()
			.log().all()
			.statusCode(200);
			System.out.println("Deveria apresentar mensagem de erro, valor superior ao limite");
	}
	
	@Test
	public void U_AlterarSimulacaoComValorPermitido() {
		given()
			.log().all()
			.contentType("application/json")
			.body("{\"nome\": \"Teste Sicredi\",\"cpf\": 17822386034,\"email\": \"sicredi@email.com\",\"valor\": 5000,\"parcelas\": 3,\"seguro\": true }")
		.when()
			.put("http://localhost:8080/api/v1/simulacoes/17822386034")
		.then()
			.log().all()
			.statusCode(200);
			System.out.println("Deveria gravar o registro");
	}
	
	@Test
	public void V_consultarSimulacaoPorCPF() {
	given()
	.when()
		.get("http://localhost:8080/api/v1/simulacoes/66414919004")
	.then()
		.log().all()
		.statusCode(200)
		.body(containsString("{\"id\":11,\"nome\":\"Fulano\",\"cpf\":\"66414919004\",\"email\":\"fulano@gmail.com\",\"valor\":11000.00,\"parcelas\":3,\"seguro\":true}"));
		System.out.println("Apresentada simulação por CPF");
	}
	
	@Test
	public void W_consultarSimulacaoPorCPFInexistente() {
	given()
	.when()
		.get("http://localhost:8080/api/v1/simulacoes/22656430455")
	.then()
		.log().all()
		.statusCode(404)
		.body(containsString("{\"mensagem\":\"CPF 22656430455 não encontrado\"}"));
		System.out.println("O CPF informado não possui simulação");
	}
	
	@Test
	public void X_ConsultaTodasSimulacoesCadastradas() {
	given()
	.when()
		.get("http://localhost:8080/api/v1/simulacoes")
	.then()
		.log().all()
		.statusCode(200)
		.body(containsString("\"id\":12,\"nome\":\"Teste Sicredi\",\"cpf\":\"17822386034\",\"email\":\"sicredi@email.com\",\"valor\":20000.00,\"parcelas\":3,\"seguro\":true},{\"id\":13,\"nome\":\"Teste Sicredi\",\"cpf\":\"15656430294\",\"email\":\"sicredi@email.com\",\"valor\":3000.00,\"parcelas\":3,\"seguro\":true},{\"id\":16,\"nome\":\"Teste Sicredi\",\"cpf\":\"999999923\",\"email\":\"sicredi@email.com\",\"valor\":2000.00,\"parcelas\":3,\"seguro\":true},{\"id\":18,\"nome\":\"Teste Sicredi\",\"cpf\":\"16666666611\",\"email\":\"sicredi@email.com\",\"valor\":-10.00,\"parcelas\":3,\"seguro\":true},{\"id\":20,\"nome\":\"Teste Sicredi\",\"cpf\":\"66666666511\",\"email\":\"sicredi@email.com\",\"valor\":2000.00,\"parcelas\":3,\"seguro\":true"));
		System.out.println("Foi apresentado todas as simulações cadastradas");
	}
	
	@Test
	public void Y_removerSimulacao() {
	given()
		.log().all()
	.when()
		.delete("http://localhost:8080/api/v1/simulacoes/11")
	.then()
		.log().all()
		.statusCode(200) // deveria retornar status code 204
		.body(is("OK"));
	System.out.println("Simulação Removida com Sucesso");
	}
	
	@Test
	public void Y_removerSimulacaoo() {
	given()
		.log().all()
	.when()
		.delete("http://localhost:8080/api/v1/simulacoes/12")
	.then()
		.log().all()
		.statusCode(200) // deveria retornar status code 204
		.body(is("OK"));
	System.out.println("Simulação Removida com Sucesso");
	}
	
	
	@Test
	public void Y_removerSimulacaooo() {
	given()
		.log().all()
	.when()
		.delete("http://localhost:8080/api/v1/simulacoes/13")
	.then()
		.log().all()
		.statusCode(200) // deveria retornar status code 204
		.body(is("OK"));
	System.out.println("Simulação Removida com Sucesso");
	}
	
	@Test
	public void Y_removerSimulacaoooo() {
	given()
		.log().all()
	.when()
		.delete("http://localhost:8080/api/v1/simulacoes/16")
	.then()
		.log().all()
		.statusCode(200) // deveria retornar status code 204
		.body(is("OK"));
	System.out.println("Simulação Removida com Sucesso");
	}
	
	@Test
	public void Y_removerSimulacaooooo() {
	given()
		.log().all()
	.when()
		.delete("http://localhost:8080/api/v1/simulacoes/18")
	.then()
		.log().all()
		.statusCode(200) // deveria retornar status code 204
		.body(is("OK"));
	System.out.println("Simulação Removida com Sucesso");
	}
	
	@Test
	public void Y_removerSimulacaoooooo() {
	given()
		.log().all()
	.when()
		.delete("http://localhost:8080/api/v1/simulacoes/20")
	.then()
		.log().all()
		.statusCode(200) // deveria retornar status code 204
		.body(is("OK"));
	System.out.println("Simulação Removida com Sucesso");
	}
	
	@Test
	public void Z_removerSimulacaoInexistente() {
	given()
		.log().all()
	.when()
		.delete("http://localhost:8080/api/v1/simulacoes/99")
	.then()
		.log().all()
		.statusCode(200)
		.body(is("OK"));
	System.out.println("Não apresenta mensagem de erro, simulação não encontrada"); // deveria retornar status code 404
	}
	
	@Test
	public void ZZ_PossuirZeroSimulacoes() {
	given()
	.when()
		.get("http://localhost:8080/api/v1/simulacoes")
	.then()
		.log().all()
		.statusCode(200)
		.body(is("[]"));
		System.out.println("Simulações Zeradas");
	}
}