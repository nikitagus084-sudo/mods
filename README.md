# Nightmare: Наблюдатель (Fabric 1.20.1)
Сборка: установи JDK 17, затем `gradle wrapper` и `./gradlew build` (нужен интернет).
Готовый .jar появится в build/libs/. Положи его + Fabric API 0.92.2 в папку mods у всех друзей.
Или открой папку в IntelliJ IDEA как Gradle-проект.
Править сюжет и случайные фразы: src/main/java/com/nightmare/ChatHorror.java

## Алтарь апгрейда
Крафт: обсидиан по кругу + Око Эндера в центре. ПКМ — окно, кидаешь вещи, жмёшь «Апгрейд».
Баланс и таблица наград: UpgraderScreenHandler.java (POINTS_FOR_100, MAX_CHANCE, roll()).
