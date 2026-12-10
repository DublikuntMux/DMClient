package com.dublikunt.dmclient.searchexport

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import kotlin.system.exitProcess
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private val PRETTY_JSON = Json { prettyPrint = true; encodeDefaults = true }
private val MIN_JSON = Json { prettyPrint = false; encodeDefaults = true }

fun main(args: Array<String>) = runBlocking {
    val opts = try {
        parseArgs(args)
    } catch (e: IllegalArgumentException) {
        System.err.println("Error: ${e.message}")
        printUsage()
        exitProcess(2)
    }
    if (opts.help) {
        printUsage()
        return@runBlocking
    }

    val exporter = SearchExporter(
        client = OkHttpClient.Builder().dns(opts.secureDns.resolver()).build(),
        maxPages = opts.maxPages,
        retries = opts.retries,
        pageDelay = opts.pageDelay
    )
    val bundle = exporter.export(opts.types)

    val json =
        if (opts.minify) MIN_JSON.encodeToString(bundle) else PRETTY_JSON.encodeToString(bundle)
    val outFile = File(opts.out).absoluteFile
    outFile.parentFile?.mkdirs()
    val temporaryFile = File(outFile.parentFile, "${outFile.name}.tmp")
    try {
        temporaryFile.writeText("$json\n")
        try {
            Files.move(temporaryFile.toPath(), outFile.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(temporaryFile.toPath(), outFile.toPath(), REPLACE_EXISTING)
        }
    } finally {
        temporaryFile.delete()
    }

    println("Wrote ${outFile.absolutePath}")
    println(
        "tags=${bundle.tags.size} artists=${bundle.artists.size} " +
                "characters=${bundle.characters.size} parodies=${bundle.parodies.size}"
    )
    println("generatedAt=${bundle.generatedAt} version=${bundle.version}")
}

internal data class Options(
    val out: String = "search-data.json",
    val maxPages: Int = 1000,
    val retries: Int = 4,
    val pageDelay: Duration = Duration.ZERO,
    val types: Set<String> = SearchExporter.TYPES.keys,
    val minify: Boolean = false,
    val help: Boolean = false,
    val secureDns: SecureDns = SecureDns.Cloudflare
)

internal fun parseArgs(args: Array<String>): Options {
    var out = "search-data.json"
    var maxPages = 1000
    var retries = 4
    var pageDelay = Duration.ZERO
    var types: Set<String> = SearchExporter.TYPES.keys
    var minify = false
    var help = false
    var secureDns = SecureDns.Cloudflare

    var i = 0
    while (i < args.size) {
        when (args[i]) {
            "--out" -> {
                out = args.getOrNull(++i) ?: throw IllegalArgumentException("--out needs a value")
            }

            "--max-pages" -> {
                maxPages = args.getOrNull(++i)?.toIntOrNull()
                    ?: throw IllegalArgumentException("--max-pages needs an integer")
                require(maxPages >= 1) { "--max-pages must be >= 1" }
            }

            "--retries" -> {
                retries = args.getOrNull(++i)?.toIntOrNull()
                    ?: throw IllegalArgumentException("--retries needs an integer")
                require(retries >= 1) { "--retries must be >= 1" }
            }

            "--page-delay-ms" -> {
                val milliseconds = args.getOrNull(++i)?.toLongOrNull()
                    ?: throw IllegalArgumentException("--page-delay-ms needs an integer")
                require(milliseconds >= 0) { "--page-delay-ms must be >= 0" }
                pageDelay = milliseconds.milliseconds
            }

            "--types" -> {
                val raw = args.getOrNull(++i)
                    ?: throw IllegalArgumentException("--types needs a value")
                types = raw.split(",").map { it.trim().lowercase() }
                    .filter { it.isNotEmpty() }.toSet()
                require(types.isNotEmpty()) { "--types must not be empty" }
                val unknown = types - SearchExporter.TYPES.keys
                require(unknown.isEmpty()) {
                    "Unknown types: $unknown. Expected subset of ${SearchExporter.TYPES.keys}"
                }
            }

            "--secure-dns" -> {
                val raw = args.getOrNull(++i)
                    ?: throw IllegalArgumentException("--secure-dns needs a value")
                secureDns = SecureDns.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
                    ?: throw IllegalArgumentException("--secure-dns must be cloudflare, google, or off")
            }

            "--minify" -> minify = true
            "--pretty" -> minify = false
            "-h", "--help" -> help = true
            else -> throw IllegalArgumentException("Unknown argument '${args[i]}'")
        }
        i++
    }
    return Options(out, maxPages, retries, pageDelay, types, minify, help, secureDns)
}

private fun printUsage() {
    println(
        """
        search-export - fetch nhentai search suggestion data and save it as JSON.

        Usage: search-export [options]

        Options:
          --out <path>         Output file (default: search-data.json)
          --types <csv>        Subset of tags,artists,characters,parodies (default: all)
          --max-pages <n>      Page cap per type; export fails if data is incomplete (default: 1000)
          --retries <n>        Retries per request on 5xx/network errors (default: 4)
          --page-delay-ms <n>  Delay between pages (default: 0)
          --secure-dns <name>  DNS resolver: cloudflare, google, off (default: cloudflare)
          --minify / --pretty  JSON formatting (default: --pretty)
          -h, --help           Show this help

        Output format downloaded by the app as its search data bundle:
          {"version":1,"generatedAt":...,"tags":[...],"artists":[...],
           "characters":[...],"parodies":[...]}

        Examples:
          ./gradlew :search-export:run --args="--out search-data.json"
          ./gradlew :search-export:run --args="--out search-data.json --types tags,artists --max-pages 5"
        """.trimIndent()
    )
}
