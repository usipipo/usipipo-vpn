package com.usipipo.vpn.data

/**
 * Representa un bloque CIDR IPv4 normalizado (ej. "10.0.0.0/8").
 * Valida que la dirección sea IPv4 y que el prefijo esté entre 0 y 32.
 */
data class Cidr(val address: Long, val prefix: Int) {
    init {
        require(prefix in 0..32) { "Prefijo CIDR inválido: $prefix" }
        require(address and mask(prefix) == address) { "Dirección no alineada al prefijo /$prefix" }
    }

    /** True si la dirección IP está contenida en este bloque. */
    fun contains(ip: Long): Boolean = (ip and mask(prefix)) == address

    companion object {
        private val IPV4_REGEX = Regex("""^(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})$""")

        /** Parsea "a.b.c.d/p" a [Cidr]. Retorna null si el formato es inválido. */
        fun parse(text: String): Cidr? {
            val parts = text.split('/')
            if (parts.size != 2) return null
            val ip = parseIpv4(parts[0]) ?: return null
            val prefix = parts[1].toIntOrNull() ?: return null
            if (prefix !in 0..32) return null
            val normalized = ip and mask(prefix)
            return Cidr(normalized, prefix)
        }

        private fun parseIpv4(text: String): Long? {
            val match = IPV4_REGEX.find(text) ?: return null
            val octets = match.groupValues.drop(1).map { it.toIntOrNull() ?: return null }
            if (octets.any { it !in 0..255 }) return null
            return (octets[0].toLong() shl 24) or
                (octets[1].toLong() shl 16) or
                (octets[2].toLong() shl 8) or
                octets[3].toLong()
        }

        /** Máscara de red para un prefijo dado (0-32). */
        fun mask(prefix: Int): Long = when (prefix) {
            0 -> 0L
            32 -> 0xFFFFFFFFL
            else -> (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
        }
    }

    override fun toString(): String {
        val a = (address shr 24) and 0xFF
        val b = (address shr 16) and 0xFF
        val c = (address shr 8) and 0xFF
        val d = address and 0xFF
        return "$a.$b.$c.$d/$prefix"
    }
}
