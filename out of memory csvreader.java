private val nThreads = 10 
    private val executorService = Executors.newFixedThreadPool(nThreads)
    private val manager = PoolingHttpClientConnectionManager()
    private val httpClient = HttpClients.custom()
        .setConnectionManager(manager)
        .build()

    fun send(body: String) {
        val post = HttpPost(URI.create("url"))
        post.setHeader("Content-Type", "application/json")
        post.entity = StringEntity(body)
        httpClient.execute(post)
    }


    fun process() {
        val lines = AtomicInteger()
        ResourceUtils.getFile("classpath:file.csv").bufferedReader().forEachLine {
            lines.getAndIncrement()
            if (lines.get() > 1) {
                val records = it.split(",")
                executorService.execute {
                    send(generate(records[0], records[1], records[2], records[3]))
                }
                if (lines.get() % 10000 == 0) println(lines)
            }
        }
        executorService.shutdown()
        try {
            if (!executorService.awaitTermination(Long.MAX_VALUE, TimeUnit.SECONDS)) {
                executorService.shutdownNow()
            }
        } catch (e: InterruptedException) {
            System.err.println(e.message)
            executorService.shutdownNow()
            Thread.currentThread().interrupt()
        }
    }
    private fun generate(id: String, firstName: String, lastName: String, dateTime: String): String {
"""JSON TEXT """
 }