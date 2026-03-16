package ru.mishlak.rksmp_pr1_12
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlin.random.Random

class FactAnimalViewModel : ViewModel() {

	private val facts = listOf(
		"Белый медведь: Его кожа черная, а шерсть прозрачная, что помогает сохранять тепло.",
		"Электрический угорь: Генерирует разряд до 860 вольт, способный оглушить даже аллигатора.",
		"Вомбат: Единственное животное в мире, чьи экскременты имеют кубическую форму.",
		"Страус: Имеет самые большие глаза среди всех наземных позвоночных.",
		"Морской конек: Самец вынашивает потомство в специальной сумке на животе.",
		"Горбатый кит: Его песни могут длиться до 20 минут и слышны на расстоянии 30 км.",
		"Панголин: Покрыт крупной чешуей из кератина, как у наших ногтей.",
		"Снежный барс: Его хвост достигает 1 метра и используется как балансир при прыжках.",
		"Рак-щелкун: Создает кавитационный пузырь, температура которого сравнима с поверхностью Солнца.",
		"Коала: Имеет уникальные отпечатки пальцев, которые почти неотличимы от человеческих.",
		"Колибри: Единственная птица, умеющая летать задом наперёд.",
		"Осьминог: Имеет три сердца и голубую кровь.",
		"Африканский слон: Уши помогают охлаждаться — через них проходит до 100 литров крови в день.",
		"Ленивец: Может задерживать дыхание под водой дольше, чем дельфин (до 40 мин)."
	)

	private val _fact = MutableStateFlow<String?>(null)
	val fact: StateFlow<String?> = _fact.asStateFlow()
	private val _isLoading = MutableStateFlow(false)
	val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
	fun getRandomFact(): Flow<String> = flow {
		val randomIndex = Random.nextInt(facts.size)
		val randomFact = facts[randomIndex]
		val delayMs = Random.nextLong(1500, 3000)
		delay(delayMs)
		emit(randomFact)
	}

	fun loadNewFact() {
		if (_isLoading.value) return
		viewModelScope.launch {
			_isLoading.value = true
			try {
				getRandomFact().collect { newFact ->
					_fact.value = newFact
				}
			} finally {
				_isLoading.value = false
			}
		}
	}
}