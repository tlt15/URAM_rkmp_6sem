import kotlinx.coroutines.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import java.io.*
import kotlin.random.*
import kotlin.system.*

@Serializable
data class User(val id: Int, val name: String)

@Serializable
data class SalesResponse(val today: String, val items: List<SalesItem>)

@Serializable
data class SalesItem(val product: String, val qty: Int, val revenue: Int)

@Serializable
data class Weather(val city: String, val temp: Int, val condition: String)

sealed class TaskRes<out T> {
	data class Success<T>(val data: T) : TaskRes<T>()
	data class Error(val message: String) : TaskRes<Nothing>()
}

suspend fun main() = runBlocking {
	val time = measureTimeMillis {
		println("Launch of tasks")
		val usersDef = async { loadUsers() }
		val salesDef = async { loadSales() }
		val weatherDef = async { loadWeather() }

		val usersRes = usersDef.await()
		val salesRes = salesDef.await()
		val weatherRes = weatherDef.await()
		println("RESULTS")
		when (usersRes) {
			is TaskRes.Success -> {
				val names = usersRes.data.map { it.name }
				println("Users -> $names")
			}

			is TaskRes.Error -> println("Error users loading -> ${usersRes.message}")
		}
		when (salesRes) {
			is TaskRes.Success -> {
				val map = salesRes.data.items.associate { it.product to it.qty }
				println("Sale stat -> $map")
			}

			is TaskRes.Error -> println("Error sales loading -> ${salesRes.message}")
		}
		when (weatherRes) {
			is TaskRes.Success -> {
				val weatherStrings = weatherRes.data.map { "${it.city}: ${it.temp} C" }
				println("Weather -> $weatherStrings")
			}

			is TaskRes.Error -> println("Error weather loading -> ${weatherRes.message}")
		}
	}
	println("All time of tasks -> ${time / 1000.0} sec")
}

suspend fun loadUsers(): TaskRes<List<User>> {
	delay(1800)
	return try {
		if (Random.nextInt(0, 10) < 3) { //рандом 30%
			throw Exception("Error")
		}
		val json = File("users.json").readText()
		val users = Json.decodeFromString<List<User>>(json)
		TaskRes.Success(users)
	} catch (e: Exception) {
		TaskRes.Error(e.message ?: "Unknown error")
	}
}

suspend fun loadSales(): TaskRes<SalesResponse> {
	delay(1200)
	return try {
		if (Random.nextInt(0, 10) < 3) {
			throw Exception("Error")
		}
		val json = File("sales.json").readText()
		val sales = Json.decodeFromString<SalesResponse>(json)
		TaskRes.Success(sales)
	} catch (e: Exception) {
		TaskRes.Error(e.message ?: "Unknown error")
	}
}

suspend fun loadWeather(): TaskRes<List<Weather>> {
	delay(2500)
	return try {
		if (Random.nextInt(0, 10) < 3) {
			throw Exception("Error")
		}
		val json = File("weather.json").readText()
		val weather = Json.decodeFromString<List<Weather>>(json)
		TaskRes.Success(weather)
	} catch (e: Exception) {
		TaskRes.Error(e.message ?: "Unknown error")
	}
}