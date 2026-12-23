<#noparse>
// Automatic source switching: one network profile drives every repository this
// workspace build touches, so a blocked upstream never has to be repaired by hand.
// Override with -PmcreatorMavenMirror=official|cn|ru, the networkProfile Gradle
// property, MCREATOR_MAVEN_MIRROR / MCREATOR_NETWORK_PROFILE, or gradle.properties.
// Default is auto: probe the official endpoints, then cache the decision.
pluginManagement {
    def requestedProfile = (settings.providers.gradleProperty('mcreatorMavenMirror').orNull
            ?: settings.providers.gradleProperty('networkProfile').orNull
            ?: System.getenv('MCREATOR_MAVEN_MIRROR')
            ?: System.getenv('MCREATOR_NETWORK_PROFILE')
            ?: 'auto').toString().trim().toLowerCase(Locale.ROOT)
    def profileAliases = ['auto': 'auto', 'mirrors': 'auto', 'official': 'official', 'public': 'official',
                          'cn': 'cn', 'china': 'cn', 'ru': 'ru', 'russia': 'ru']
    if (!profileAliases.containsKey(requestedProfile)) {
        throw new GradleException("Unknown network profile '" + requestedProfile + "'. Use auto, official, cn, or ru.")
    }
    def requestedMode = profileAliases.get(requestedProfile)

    def timeoutMs = 2000
    def cacheTtlMs = 30L * 60L * 1000L

    // A reachable endpoint must answer with real metadata; captive portals and
    // proxy interstitials return 200 with an HTML page and are rejected.
    def probe = { String url ->
        def connection = null
        try {
            connection = new URL(url).openConnection()
            connection.connectTimeout = timeoutMs
            connection.readTimeout = timeoutMs
            connection.instanceFollowRedirects = true
            connection.requestMethod = 'GET'
            connection.setRequestProperty('Accept', 'application/xml,text/xml,application/x-maven-pom+xml,*/*;q=0.1')
            connection.setRequestProperty('Accept-Encoding', 'identity')
            connection.setRequestProperty('Range', 'bytes=0-255')
            connection.setRequestProperty('User-Agent', 'MCreator-Generator-Network/1.0')
            def status = connection.responseCode
            if (status < 200 || status >= 400) {
                return -1L
            }
            def body = new ByteArrayOutputStream()
            def input = connection.inputStream
            try {
                def chunk = new byte[256]
                def read = input.read(chunk)
                if (read <= 0) {
                    return -1L
                }
                body.write(chunk, 0, read)
            } finally {
                input.close()
            }
            def head = body.toString('UTF-8').trim().toLowerCase(Locale.ROOT)
            if (head.isEmpty() || head.startsWith('<!doctype html') || head.startsWith('<html')) {
                return -1L
            }
            return 0L
        } catch (Exception ignored) {
            return -1L
        } finally {
            if (connection != null) {
                try {
                    connection.disconnect()
                } catch (Exception ignored) {
                }
            }
        }
    }

    def probeLatency = { String url ->
        def started = System.nanoTime()
        if (probe(url) < 0L) {
            return -1L
        }
        return (System.nanoTime() - started) / 1000000L
    }

    // Official endpoints cover every upstream this workspace resolves from:
    // Forge artifacts, ForgeGradle itself, Maven Central and the plugin portal.
    def officialEndpoints = [
            'https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml',
            'https://maven.minecraftforge.net/net/minecraftforge/gradle/ForgeGradle/maven-metadata.xml',
            'https://repo.maven.apache.org/maven2/org/slf4j/slf4j-api/maven-metadata.xml',
            'https://plugins.gradle.org/m2/org/gradle/toolchains/foojay-resolver-convention/maven-metadata.xml'
    ]

    def cnCandidates = [
            [name: 'AliyunPublic', url: 'https://maven.aliyun.com/repository/public/org/slf4j/slf4j-api/maven-metadata.xml'],
            [name: 'TencentPublic', url: 'https://mirrors.cloud.tencent.com/nexus/repository/maven-public/org/slf4j/slf4j-api/maven-metadata.xml'],
            [name: 'HuaweiPublic', url: 'https://repo.huaweicloud.com/repository/maven/org/slf4j/slf4j-api/maven-metadata.xml'],
            [name: 'BMCLAPI', url: 'https://bmclapi2.bangbang93.com/maven/net/minecraftforge/forge/maven-metadata.xml']
    ]

    def ruCandidates = [
            [name: 'GitVerseCentral', url: 'https://mvn-mirror.gitverse.ru/org/slf4j/slf4j-api/maven-metadata.xml'],
            [name: 'GoogleCentral', url: 'https://maven-central.storage-download.googleapis.com/maven2/org/slf4j/slf4j-api/maven-metadata.xml']
    ]

    def bestCandidate = { candidates ->
        def best = null
        candidates.each { candidate ->
            def latency = probeLatency(candidate.url)
            if (latency >= 0L && (best == null || latency < best.latency)) {
                best = [name: candidate.name, url: candidate.url, latency: latency]
            }
        }
        return best
    }

    def locale = Locale.getDefault()
    def localeRegion = (locale.country in ['RU', 'BY', 'KZ'] || locale.language == 'ru') ? 'ru' : 'cn'

    def cacheFile = new File(settings.gradle.gradleUserHomeDir, 'caches/generator-forge/network-profile.properties')
    def profile = null
    def profileSource = null

    if (requestedMode != 'auto') {
        profile = requestedMode
        profileSource = 'explicit'
    } else {
        def cachedProfile = null
        if (cacheFile.isFile()) {
            try {
                def properties = new Properties()
                cacheFile.withInputStream { properties.load(it) }
                def cachedValue = properties.getProperty('profile')
                def cachedAt = properties.getProperty('timestamp')
                if (cachedAt != null && cachedValue in ['official', 'cn', 'ru']) {
                    def age = System.currentTimeMillis() - Long.parseLong(cachedAt)
                    if (age >= 0L && age <= cacheTtlMs) {
                        cachedProfile = cachedValue
                    }
                }
            } catch (Exception ignored) {
            }
        }
        if (cachedProfile != null) {
            profile = cachedProfile
            profileSource = 'cached'
        } else {
            def officialReachable = officialEndpoints.every { probe(it) >= 0L }
            if (officialReachable) {
                profile = 'official'
                profileSource = 'probed'
            } else {
                def cnCandidate = bestCandidate(cnCandidates)
                def ruCandidate = bestCandidate(ruCandidates)
                if (cnCandidate == null && ruCandidate == null) {
                    profile = 'official'
                    profileSource = 'fallback'
                } else if (ruCandidate == null) {
                    profile = 'cn'
                    profileSource = 'probed'
                } else if (cnCandidate == null) {
                    profile = 'ru'
                    profileSource = 'probed'
                } else {
                    if (cnCandidate.latency == ruCandidate.latency) {
                        profile = localeRegion
                    } else {
                        profile = cnCandidate.latency < ruCandidate.latency ? 'cn' : 'ru'
                    }
                    profileSource = 'probed'
                }
            }
            try {
                cacheFile.parentFile.mkdirs()
                def properties = new Properties()
                properties.setProperty('profile', profile)
                properties.setProperty('timestamp', String.valueOf(System.currentTimeMillis()))
                cacheFile.withOutputStream { properties.store(it, 'Forge generator network profile') }
            } catch (Exception ignored) {
            }
        }
    }

    settings.ext.networkProfile = profile
    settings.ext.networkProfileSource = profileSource
    // The project build resolves ForgeGradle repositories itself, so the decision
    // is published on gradle.ext as well.
    gradle.ext.networkProfile = profile
    gradle.ext.networkProfileSource = profileSource
    println('[network] profile=' + profile + ' (' + profileSource + ')')

    def pluginRepos = []
    def addPluginRepo = { String name, String url ->
        if (!pluginRepos.any { it.name == name }) {
            pluginRepos << [name: name, url: url]
        }
    }
    def probedRegional = profileSource == 'probed'
    if (profile == 'cn') {
        addPluginRepo('AliyunGradlePlugin', 'https://maven.aliyun.com/repository/gradle-plugin')
        addPluginRepo('AliyunPublic', 'https://maven.aliyun.com/repository/public')
        addPluginRepo('TencentPublic', 'https://mirrors.cloud.tencent.com/nexus/repository/maven-public/')
        addPluginRepo('HuaweiPublic', 'https://repo.huaweicloud.com/repository/maven/')
        if (!probedRegional) {
            addPluginRepo('BMCLAPI', 'https://bmclapi2.bangbang93.com/maven')
        }
    } else if (profile == 'ru') {
        addPluginRepo('GitVerseCentral', 'https://mvn-mirror.gitverse.ru')
        addPluginRepo('GoogleCentral', 'https://maven-central.storage-download.googleapis.com/maven2/')
    }
    addPluginRepo('GradlePluginPortal', 'https://plugins.gradle.org/m2/')
    addPluginRepo('MavenCentral', 'https://repo.maven.apache.org/maven2/')
    addPluginRepo('MinecraftForge', 'https://maven.minecraftforge.net/')

    repositories {
        mavenLocal()
        pluginRepos.each { repo ->
            maven {
                name = repo.name
                url = repo.url
            }
        }
    }
}

plugins {
    id 'org.gradle.toolchains.foojay-resolver-convention' version '1.0.0'
}

if (!(gradle.ext.networkProfile in ['official', 'cn', 'ru'])) {
    throw new GradleException('Network profile selection failed.')
}

</#noparse>
