package src.test.kotlin

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import service.CapitalGainsService
import model.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CapitalGainsTests {
    private val mapper = jacksonObjectMapper()

    private fun runCase(input: String, expected: List<TaxResultModel>) {
        val service = CapitalGainsService()
        val ops: List<OperationModel> = mapper.readValue(input)
        val results = ops.map { service.process(it) }
        assertEquals(expected, results)
    }

    @Test
    fun `case 1 - apenas compras (nenhum imposto)`() {
        val input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 1000},{\"operation\":\"buy\", \"unit-cost\":20.00, \"quantity\": 1000}]"
        val expected = listOf(TaxResultModel(0.0), TaxResultModel(0.0))
        runCase(input, expected)
    }

    @Test
    fun `case 2 - venda abaixo do limite de isencao`() {
        val input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000},{\"operation\":\"sell\", \"unit-cost\":5.00, \"quantity\": 5000},{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 3000}]"
        val expected = listOf(TaxResultModel(0.0), TaxResultModel(0.0), TaxResultModel(1000.0))
        runCase(input, expected)
    }

    @Test
    fun `case 4 - prejuizo total`() {
        val input = "[{\"operation\":\"buy\", \"unit-cost\":50.00, \"quantity\": 1000},{\"operation\":\"sell\", \"unit-cost\":10.00, \"quantity\": 1000}]"
        val expected = listOf(TaxResultModel(0.0), TaxResultModel(0.0))
        runCase(input, expected)
    }

    @Test
    fun `case 5 - lucro pequeno isento`() {
        val input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 1000},{\"operation\":\"sell\", \"unit-cost\":30.00, \"quantity\": 100}]"
        val expected = listOf(TaxResultModel(0.0), TaxResultModel(0.0))
        runCase(input, expected)
    }

    @Test
    fun `case 6 - lucro acima do limite`() {
        val input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 20000},{\"operation\":\"sell\", \"unit-cost\":30.00, \"quantity\": 10000}]"
        val expected = listOf(TaxResultModel(0.0), TaxResultModel(40000.0))
        runCase(input, expected)
    }

    @Test
    fun `case 7 - sequencia complexa da spec`() {
        val input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000},{\"operation\":\"sell\", \"unit-cost\":2.00, \"quantity\": 5000},{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 2000},{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 2000},{\"operation\":\"sell\", \"unit-cost\":25.00, \"quantity\": 1000},{\"operation\":\"buy\", \"unit-cost\":20.00, \"quantity\": 10000},{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 5000},{\"operation\":\"sell\", \"unit-cost\":30.00, \"quantity\": 4350},{\"operation\":\"sell\", \"unit-cost\":30.00, \"quantity\": 650}]"
        val expected = listOf(TaxResultModel(0.0), TaxResultModel(0.0), TaxResultModel(0.0), TaxResultModel(0.0), TaxResultModel(3000.0), TaxResultModel(0.0), TaxResultModel(0.0), TaxResultModel(3700.0), TaxResultModel(0.0))
        runCase(input, expected)
    }

    @Test
    fun `case 9 - prejuizo compensando lucro posterior`() {
        val input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000},{\"operation\":\"sell\", \"unit-cost\":5.00, \"quantity\": 5000},{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 5000}]"
        val expected = listOf(TaxResultModel(0.0), TaxResultModel(0.0), TaxResultModel(5000.0))
        runCase(input, expected)
    }

    @Test
    fun `case 10 - venda com lucro exatamente no limite`() {
        val input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 1000},{\"operation\":\"sell\", \"unit-cost\":30.00, \"quantity\": 666}]"
        val expected = listOf(TaxResultModel(0.0), TaxResultModel(0.0)) // abaixo do limite de 20000
        runCase(input, expected)
    }
}