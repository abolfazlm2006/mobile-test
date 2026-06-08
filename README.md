# آب‌وهوا ایران (AzWeather)

اپلیکیشن آب‌وهوا برای شهرهای ایران با رابط کاربری مدرن.

## ویژگی‌ها

- 🌤 نمایش آب‌وهوای فعلی با جزئیات کامل
- 📅 پیش‌بینی ۵ روزه
- 🏙 انتخاب از ۲۰ شهر مهم ایران
- 🎨 پس‌زمینه پویا بر اساس شرایط آب‌وهوا
- 🔄 بارگذاری مجدد با کشیدن صفحه به پایین
- 🌙 تشخیص خودکار روز و شب
- 📱 طراحی مدرن با Material Design

## راه‌اندازی

### ۱. دریافت کلید API

به [OpenWeatherMap](https://openweathermap.org/api) مراجعه کنید و یک حساب کاربری رایگان بسازید. سپس کلید API خود را دریافت کنید.

### ۲. تنظیم کلید API

در فایل `app/src/main/java/com/azweather/app/MainActivity.java` مقدار زیر را پیدا کنید:

```java
private static final String API_KEY = "YOUR_API_KEY_HERE";
```

و آن را با کلید API خود جایگزین کنید.

### ۳. ساخت و اجرا

```bash
./gradlew installDebug
```

یا پروژه را در Android Studio باز کنید و روی Run کلیک کنید.

## ساختار پروژه

```
app/
├── src/main/
│   ├── java/com/azweather/app/
│   │   ├── MainActivity.java          # صفحه اصلی
│   │   ├── api/
│   │   │   ├── WeatherApi.java        # رابط Retrofit
│   │   │   └── RetrofitClient.java    # تنظیمات شبکه
│   │   ├── model/
│   │   │   ├── WeatherResponse.java   # مدل آب‌وهوای فعلی
│   │   │   └── ForecastResponse.java  # مدل پیش‌بینی
│   │   └── adapter/
│   │       └── ForecastAdapter.java   # آداپتر لیست پیش‌بینی
│   └── res/
│       ├── layout/                    # طرح‌بندی صفحات
│       ├── values/                    # رشته‌ها و رنگ‌ها
│       └── drawable/                  # پس‌زمینه‌ها
└── build.gradle                       # وابستگی‌ها
```

## شهرهای پشتیبانی‌شده

تهران، اصفهان، شیراز، تبریز، مشهد، اهواز، کرمان، یزد، رشت، کرمانشاه، ارومیه، همدان، زاهدان، بندرعباس، قم، گرگان، بوشهر، اردبیل، سنندج، بیرجند

## مجوز

این پروژه برای استفاده آموزشی ایجاد شده است.
