package service

import model.OperationModel
import model.TaxResultModel
import kotlin.math.round

//Service que mantém cada linha de operação em estado de memória.
class CapitalGainsService {
    private var averagePrice: Double = 0.0
    private var quantityHeld: Long = 0L
    private var accumulatedLoss: Double = 0.0


    companion object {
        private const val EXEMPTION_THRESHOLD = 20000.0
        private const val TAX_RATE = 0.2
    }

    fun process(operation: OperationModel): TaxResultModel {
        return when (operation.operation.lowercase()) {
            "buy" -> processBuy(operation.unitCost, operation.quantity)
            "sell" -> processSell(operation.unitCost, operation.quantity)
            else -> throw IllegalArgumentException("Unknown operation: ${operation.operation}")
        }
    }

    private fun processBuy(unitCost: Double, qty: Long): TaxResultModel {
        // Recalcula a média ponderada
        val currentTotal = averagePrice * quantityHeld
        val newTotal = currentTotal + unitCost * qty
        quantityHeld += qty
        averagePrice = if (quantityHeld == 0L) 0.0 else newTotal / quantityHeld
        averagePrice = roundTo2(averagePrice)
        return TaxResultModel(0.0)
    }

    private fun processSell(unitCost: Double, qty: Long): TaxResultModel {
        // valor total da operação
        val totalOperation = unitCost * qty

        // lucro bruto (pode ser negativo)
        val profit = (unitCost - averagePrice) * qty

        // atualizar quantidade mantida
        quantityHeld -= qty

        var tax = 0.0

        // independentemente do limite de isenção, prejuízos computam para redução
        if (profit < 0) {
            accumulatedLoss += -profit
            accumulatedLoss = roundTo2(accumulatedLoss)
            return TaxResultModel(0.0)
        }

        // se total da operação <= 20000 -> isento (mas prejuízo anterior continua)
        if (totalOperation <= EXEMPTION_THRESHOLD) {
            return TaxResultModel(0.0)
        }

        // deduzir prejuízos acumulados
        var taxableProfit = profit
        if (accumulatedLoss > 0) {
            val remaining = taxableProfit - accumulatedLoss
            if (remaining <= 0) {
                // prejuízo cobre todo lucro
                accumulatedLoss = roundTo2(-remaining) // armazenar o que sobrou como perda
                taxableProfit = 0.0
            } else {
                taxableProfit = remaining
                accumulatedLoss = 0.0
            }
        }

        if (taxableProfit > 0) {
            tax = taxableProfit * TAX_RATE
            tax = roundTo2(tax)
        }

        return TaxResultModel(tax)
    }

    private fun roundTo2(value: Double): Double {
        // arredonda para 2 casas decimais usando operação consistente
        return (round(value * 100.0) / 100.0)
    }

    // métodos para teste
    fun reset() {
        averagePrice = 0.0
        quantityHeld = 0
        accumulatedLoss = 0.0
    }
}