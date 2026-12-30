import com.rabie.tv2.domain.playback.PlaybackCommandOwner191Test
fun main() {
    val test = PlaybackCommandOwner191Test()
    val methods = test.javaClass.declaredMethods.filter { it.getAnnotation(org.junit.Test::class.java) != null }.sortedBy { it.name }
    methods.forEach { method -> method.invoke(test); println("PASS: ${method.name}") }
    println("PASS: ${methods.size} PlaybackCommandOwner191 test methods (local assertion-compatible JUnit stub; not Gradle/JUnit runner)")
}
