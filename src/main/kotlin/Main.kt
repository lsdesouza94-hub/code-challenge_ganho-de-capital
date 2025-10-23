import model.OperationModel
import service.CapitalGainsService
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import java.io.File

fun main() {
    val mapper = jacksonObjectMapper()

    val lines: Sequence<String> = try {
        val file = File("input.txt")
        if (file.exists()) file.readLines().asSequence() else generateSequence { readlnOrNull() }
    } catch (_: Exception) {
        generateSequence { readlnOrNull() }
    }

    val service = CapitalGainsService()

    lines.forEach { line ->
        // finaliza quando a linha esta vazia
        if (line.trim().isEmpty()) return@forEach

        // reseta depois de cada linha
        service.reset()

        val operations: List<OperationModel> = mapper.readValue(line)
        val results = operations.map { service.process(it) }

        // imprime o JSON
        println(mapper.writeValueAsString(results))
    }
}