package com.gonzalodlopez.agendify

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class AgendifyApplication

fun main(args: Array<String>) {
    runApplication<AgendifyApplication>(*args)
}
