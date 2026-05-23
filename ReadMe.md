# Hardware Security Checker

An Android application built with Jetpack Compose and Material Expressive design to diagnose and verify hardware-backed security isolation boundaries (TEE, StrongBox, Software) on Android devices.

> 🤖 **AI-Generated Project**
> This project was fully architected, engineered, and documented with the assistance of Artificial Intelligence.

## Features
* **True Hardware Attestation:** Dynamically generates real cryptographic keys within the `AndroidKeyStore` to inspect `KeyInfo.securityLevel` (API 31+), ensuring diagnostic accuracy rather than relying blindly on static system manifests.
* **Material Expressive UI:** Implements modern, highly rounded asymmetric shapes, fluid layouts, and clear contextual descriptions.
* **Dynamic Dark Theme:** Automatically adapts to system-wide dark/light mode configurations without runtime restarts.
* **Clean Code Architecture:** Completely contained in a single standalone `ComponentActivity` with modern Jetpack Compose APIs, avoiding legacy `Icons.*` components and utilizing safe backward compatibility handling for deprecated APIs.

## How It Works
1. **System Manifest Check:** Queries the `PackageManager` for the declaration of `FEATURE_STRONGBOX_KEYSTORE`.
2. **Standard Keystore Test:** Generates an AES-256 key without mandatory flags to evaluate default Android behavior (which typically defaults to the Trusted Execution Environment, or TEE).
3. **StrongBox Isolation Test:** Explicitly requests key allocation inside the physical Secure Element chip to verify its runtime availability, integrity, and memory limits.

---

# Hardware Security Checker (Анализатор Аппаратной Защиты)

Android-приложение на Jetpack Compose с дизайном Material Expressive, предназначенное для диагностики и проверки уровней изолированной аппаратной защиты (TEE, StrongBox, Software) на мобильных устройствах.

> 🤖 **Проект сгенерирован ИИ**
> Данный проект был полностью спроектирован, написан и задокументирован с помощью искусственного интеллекта.

## Возможности
* **Реальная проверка оборудования:** Динамически генерирует криптографические ключи внутри `AndroidKeyStore` для чтения `KeyInfo.securityLevel` (API 31+), гарантируя точность диагностики вместо слепого доверия статическим файлам манифеста системы.
* **Интерфейс Material Expressive:** Современный дизайн, использующий выразительные асимметричные формы, увеличенные радиусы скругления карточек и подробное контекстное описание каждого теста.
* **Динамическая темная тема:** Автоматически адаптируется под системные настройки режима «День/Ночь» на лету, без перезапуска экрана.
* **Чистая архитектура кода:** Весь код полностью изолирован в одной `ComponentActivity` с использованием современных декларативных подходов Compose, без использования устаревших компонентов `Icons.*` и с безопасным разделением API для deprecated-методов.

## Как это работает
1. **Проверка системного манифеста:** Запрашивает у `PackageManager` декларацию поддержки фичи `FEATURE_STRONGBOX_KEYSTORE`.
2. **Стандартный тест Keystore:** Генерирует ключ AES-256 без принудительных флагов, оценивая поведение Android по умолчанию (в большинстве случаев система выбирает TEE — среду доверенного исполнения).
3. **Тест изоляции StrongBox:** Явно запрашивает аллокацию ключа внутри выделенного физического чипа Secure Element, проверяя его доступность в рантайме, целостность драйверов и отсутствие переполнения памяти чипа.