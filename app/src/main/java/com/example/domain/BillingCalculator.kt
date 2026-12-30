package com.example.domain

import com.example.data.local.MakingChargeType
import java.math.BigDecimal
import java.math.RoundingMode

data class DraftInvoiceLine(
    val localId: String = java.util.UUID.randomUUID().toString(),
    val inventoryItemId: Long? = null,
    val itemName: String,
    val metalType: String,
    val purity: String,
    val weightGrams: Double,
    val quantity: Int,
    val ratePerGram: Double,
    val makingType: String = MakingChargeType.PERCENT,
    val makingValue: Double = 0.0,
    val stoneAmount: Double = 0.0
) {
    val metalValue: Double
        get() = BillingCalculator.round2(weightGrams * ratePerGram)

    val makingChargeAmount: Double
        get() = BillingCalculator.calcMakingCharge(metalValue, weightGrams, quantity, makingType, makingValue)

    val lineTotal: Double
        get() = BillingCalculator.round2(metalValue + makingChargeAmount + stoneAmount)
}

data class InvoiceTotals(
    val metalSubtotal: Double,
    val makingTotal: Double,
    val stoneTotal: Double,
    val grossSubtotal: Double,
    val discountAmount: Double,
    val oldGoldDeduction: Double,
    val taxableAmount: Double,
    val gstPercent: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val gstTotal: Double,
    val grandTotal: Double,
    val amountPaid: Double,
    val balanceDue: Double
)

data class OldGoldCalculation(
    val grossWeightGrams: Double,
    val purityPercent: Double,
    val netPureWeightGrams: Double,
    val ratePerGram: Double,
    val grossValue: Double,
    val deductionPercent: Double,
    val deductionAmount: Double,
    val exchangeValue: Double
)

object BillingCalculator {

    fun round2(value: Double): Double {
        if (!value.isFinite()) return 0.0
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()
    }

    fun round3(value: Double): Double {
        if (!value.isFinite()) return 0.0
        return BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).toDouble()
    }

    fun calcMakingCharge(
        metalValue: Double,
        weightGrams: Double,
        quantity: Int,
        makingType: String,
        makingValue: Double
    ): Double {
        val safeVal = makingValue.coerceAtLeast(0.0)
        return when (makingType) {
            MakingChargeType.PERCENT -> round2(metalValue * (safeVal / 100.0))
            MakingChargeType.PER_GRAM -> round2(weightGrams.coerceAtLeast(0.0) * safeVal)
            MakingChargeType.FIXED -> round2(safeVal * quantity.coerceAtLeast(1))
            else -> 0.0
        }
    }

    fun calculateInvoiceTotals(
        lines: List<DraftInvoiceLine>,
        discountAmount: Double,
        oldGoldDeduction: Double,
        gstPercent: Double,
        amountPaid: Double
    ): InvoiceTotals {
        val metalSub = round2(lines.sumOf { it.metalValue })
        val makingTot = round2(lines.sumOf { it.makingChargeAmount })
        val stoneTot = round2(lines.sumOf { it.stoneAmount })
        val gross = round2(metalSub + makingTot + stoneTot)
        val safeDiscount = round2(discountAmount.coerceIn(0.0, gross))
        val afterDiscount = round2((gross - safeDiscount).coerceAtLeast(0.0))
        val safeGstPct = gstPercent.coerceIn(0.0, 28.0)
        // GST applies on jewellery taxable value (after trade discount, before old gold settlement)
        val gstTotal = round2(afterDiscount * (safeGstPct / 100.0))
        val cgst = round2(gstTotal / 2.0)
        val sgst = round2(gstTotal - cgst)
        val billWithGst = round2(afterDiscount + gstTotal)
        val safeOldGold = round2(oldGoldDeduction.coerceIn(0.0, billWithGst))
        val grandTotal = round2((billWithGst - safeOldGold).coerceAtLeast(0.0))
        val safePaid = round2(amountPaid.coerceIn(0.0, grandTotal))
        val balance = round2((grandTotal - safePaid).coerceAtLeast(0.0))

        return InvoiceTotals(
            metalSubtotal = metalSub,
            makingTotal = makingTot,
            stoneTotal = stoneTot,
            grossSubtotal = gross,
            discountAmount = safeDiscount,
            oldGoldDeduction = safeOldGold,
            taxableAmount = afterDiscount,
            gstPercent = safeGstPct,
            cgstAmount = cgst,
            sgstAmount = sgst,
            gstTotal = gstTotal,
            grandTotal = grandTotal,
            amountPaid = safePaid,
            balanceDue = balance
        )
    }

    fun calculateOldGoldExchange(
        grossWeightGrams: Double,
        purityPercent: Double,
        ratePerGram: Double,
        deductionPercent: Double
    ): OldGoldCalculation {
        val gw = round3(grossWeightGrams.coerceAtLeast(0.0))
        val purity = purityPercent.coerceIn(0.0, 100.0)
        val rate = ratePerGram.coerceAtLeast(0.0)
        val dedPct = deductionPercent.coerceIn(0.0, 100.0)

        val netPureWeight = round3(gw * (purity / 100.0))
        val grossVal = round2(netPureWeight * rate)
        val dedAmt = round2(grossVal * (dedPct / 100.0))
        val exchangeVal = round2((grossVal - dedAmt).coerceAtLeast(0.0))

        return OldGoldCalculation(
            grossWeightGrams = gw,
            purityPercent = purity,
            netPureWeightGrams = netPureWeight,
            ratePerGram = rate,
            grossValue = grossVal,
            deductionPercent = dedPct,
            deductionAmount = dedAmt,
            exchangeValue = exchangeVal
        )
    }
}
