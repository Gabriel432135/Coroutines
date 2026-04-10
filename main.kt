import kotlinx.coroutines.*
import kotlin.system.*

fun main() {
    val time = measureTimeMillis{
        runBlocking{
            println("${Thread.currentThread().name} - runBlocking function")
            println("Weather forecast")
            println(getWeatherReport())
            println("Have a good day!")
            
            launch{
                println("${Thread.currentThread().name} - launch function")
                withContext(Dispatchers.Default){
                    println("${Thread.currentThread().name} - withContext function")
                    delay(1000)
                    println("10 results found.")
                }
            }
             println("${Thread.currentThread().name} - end of launch function")
            
        }
    }
    println("Execution time: ${time / 1000.0} seconds")
}

suspend fun getForecast(): String{
    delay(1000)
    return "Sunny"
}

suspend fun getTemperature(): String{
    delay(500)
    throw AssertionError("temperature is invalid")
    return "30\u00b0C"
}

suspend fun getWeatherReport() = coroutineScope{
    val forecast: Deferred<String> = async{ getForecast() }
    val temperature: Deferred<String> = async{ 
        try{
        	getTemperature()
        }catch(e: AssertionError){
            println("Caught exception $e")
            "{ No temperature found }"
        }
    }
    
    delay(200)
    //"${forecast.await()} ${temperature.await()}"
    temperature.cancel()
    forecast.await()
}