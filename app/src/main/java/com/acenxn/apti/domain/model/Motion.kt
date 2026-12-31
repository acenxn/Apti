package com.acenxn.apti.domain.model

internal fun Exercise.motion(): WordProblem {
    val speed = 10 + 2*n
    val hours = 2 + index%5
    val distance = speed*hours
    val bars = ComparisonBars("One hour · $speed km", speed, "Whole trip · $distance km", distance)
    return when (pattern) {
        Aptitude.DISTANCE -> build("A bus travels at $speed km/h for $hours hours. How many kilometres does it cover?",
            distance, " km", "What does $speed km/h tell you?",
            choice("Kilometres each hour", "Total trip length", "Hours per kilometre"),
            "Every hour adds another $speed km.",
            choice("$speed × $hours", "$speed ÷ $hours", "$speed + $hours"),
            "Take $hours equal groups of $speed kilometres.",
            "Halve the even speed to ${speed/2} and double the time to ${2*hours}.",
            "${speed/2} × ${2*hours} = $distance km.",
            "Multiply the hourly distance of $speed km by the duration of $hours hours.", bars)
        Aptitude.SPEED -> build("A coach travels $distance km in $hours hours. What is its average speed in km/h?",
            speed, " km/h", "What does average speed measure?",
            choice("Distance per hour", "Hours per kilometre", "Total distance"),
            "Split the full distance equally over the hours.",
            choice("$distance ÷ $hours", "$hours ÷ $distance", "$distance × $hours"),
            "Divide kilometres by hours to get km/h.",
            "The first ${10*hours} km account for 10 km/h. Divide the remaining ${distance-10*hours} by $hours.",
            "10 + ${speed-10} = $speed km/h.",
            "Let speed be x. Then $hours × x = $distance. Divide by $hours.", bars)
        Aptitude.TIME -> build("A journey is $distance km long. At $speed km/h, how many hours will it take?",
            hours, " hours", "What are you counting?",
            choice("Groups of $speed km", "Kilometres per hour", "Groups of $distance km"),
            "Every $speed km takes an hour. Count how many fit in $distance km.",
            choice("$distance ÷ $speed", "$speed ÷ $distance", "$speed × $distance"),
            "Divide the total distance by the hourly distance.",
            "Halve both numbers. $distance ÷ $speed becomes ${distance/2} ÷ ${speed/2}.",
            "That makes $hours hours.",
            "Set $speed × time = $distance. Divide both sides by $speed.", bars)
        Aptitude.MEET -> {
            val slower = speed-10
            val sum = speed+slower
            val gap = sum*hours
            build("Two cars start $gap km apart and drive towards each other at $speed and $slower km/h. In how many hours do they meet?",
                hours, " hours", "How does the distance between them shrink?",
                choice("Add the speeds", "Subtract the speeds", "Use the faster car alone"),
                "Both cars reduce the gap at the same time.",
                choice("$gap ÷ $sum", "$gap ÷ 10", "$gap ÷ $speed"),
                "In one hour they close $speed + $slower = $sum km.",
                "Treat the cars as one moving at $sum km/h.", "$gap ÷ $sum = $hours hours.",
                "At time t their distances add to $gap. Solve $speed × t + $slower × t = $gap.",
                ComparisonBars("Faster car · $distance km", distance, "Slower car · ${slower*hours} km", slower*hours))
        }
        Aptitude.TRAIN -> {
            val metres = (2+index%4)*5
            val kph = metres*18/5
            val train = metres*8
            val platform = metres*(n+6)
            val full = train+platform
            build("A $train m train passes a $platform m platform at $kph km/h. How many seconds until the whole train clears it?",
                full/metres, " seconds", "How far does the front of the train travel?",
                choice("Both lengths added", "Platform length only", "Train length only"),
                "After the front reaches the end, the rear still has one train length to go.",
                choice("$full ÷ $metres", "$platform ÷ $metres", "$full ÷ $kph"),
                "Convert $kph km/h to m/s by multiplying by 5/18. Use $metres m/s.",
                "The train takes 8 seconds to pass a point. The platform adds $platform ÷ $metres = ${n+6} seconds.",
                "8 + ${n+6} = ${full/metres} seconds.",
                "Total distance is $full m. Speed is $kph × 1000 ÷ 3600 = $metres m/s. Divide distance by speed.",
                ComparisonBars("Platform · $platform m", platform, "Full crossing · $full m", full))
        }
        else -> error("Expected a travel problem")
    }
}
