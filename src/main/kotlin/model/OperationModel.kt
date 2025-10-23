package model

import com.fasterxml.jackson.annotation.JsonProperty

data class OperationModel(
    val operation: String,
    @param:JsonProperty("unit-cost")
    val unitCost: Double,
    val quantity: Long
)