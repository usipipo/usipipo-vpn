package com.usipipo.vpn.data

/**
 * Operaciones de túnel dividido: resta de bloques CIDR para calcular AllowedIPs.
 * Dado un bloque base y una lista de exclusiones, devuelve los bloques que quedan.
 */
object SplitTunnel {

    /**
     * Resta los bloques [exclude] del bloque [base].
     * Si [exclude] está vacío, devuelve [base].
     * Si [base] está completamente contenido en alguna exclusión, devuelve lista vacía.
     */
    fun subtract(base: Cidr, exclude: List<Cidr>): List<Cidr> {
        if (exclude.isEmpty()) return listOf(base)
        if (exclude.any { it.contains(base.address) && it.prefix <= base.prefix }) return emptyList()

        var remaining = listOf(base)
        for (ex in exclude) {
            remaining = remaining.flatMap { block -> subtractOne(block, ex) }
            if (remaining.isEmpty()) break
        }
        return remaining
    }

    private fun subtractOne(block: Cidr, ex: Cidr): List<Cidr> {
        if (!ex.contains(block.address) || ex.prefix > block.prefix) {
            // La exclusión no afecta a este bloque
            return listOf(block)
        }
        if (ex.prefix == block.prefix) {
            // Mismo bloque: se elimina completamente
            return emptyList()
        }

        // La exclusión está contenida en el bloque: hay que dividir
        val result = mutableListOf<Cidr>()
        var current = block
        var next = block.prefix + 1

        while (next <= 32) {
            val half = split(current)
            val containsEx = half.firstOrNull { it.contains(ex.address) && it.prefix <= ex.prefix }
            if (containsEx == null) {
                // Ninguna mitad contiene la exclusión: no debería pasar
                result.addAll(half)
                break
            }
            val other = half.first { it != containsEx }
            result.add(other)
            current = containsEx
            if (current.prefix == ex.prefix) break
            next++
        }
        return result
    }

    private fun split(block: Cidr): List<Cidr> {
        val next = block.prefix + 1
        if (next > 32) return listOf(block)
        val bit = 1L shl (32 - next)
        val low = Cidr(block.address, next)
        val high = Cidr(block.address or bit, next)
        return listOf(low, high)
    }
}
