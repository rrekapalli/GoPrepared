/// Weather stays on generated card detail until a live provider is enabled.
abstract class WeatherProvider {
  Future<String?> weatherFor(String location);
}

class CardDetailWeatherProvider implements WeatherProvider {
  @override
  Future<String?> weatherFor(String location) async => null;
}
