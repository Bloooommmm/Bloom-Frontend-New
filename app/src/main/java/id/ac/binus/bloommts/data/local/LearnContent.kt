package id.ac.binus.bloommts.data.local

import id.ac.binus.bloommts.data.model.LearnArticle
import id.ac.binus.bloommts.data.model.LearnCategory

// Temporary file until backend is ready

object LearnContent {
    val articles: List<LearnArticle> = listOf(
        LearnArticle(
            id = "first-period-preparation",
            title = "Getting Ready for Your First Period",
            description = "Learn what to expect and how to prepare yourself.",
            category = LearnCategory.FIRST_PERIOD,
            readingTime = 1,
            content = """
                Your first period is a natural part of growing up.
                It is okay to feel curious, nervous, or unsure.

                You can prepare a small period kit with sanitary
                pads, spare underwear, and a small pouch.

                If your period starts at school and you do not have
                a pad, ask a trusted teacher or school nurse for help.

                Remember that everyone experiences their first
                period differently.
            """.trimIndent(),
            sourceUrl = "https://www.nhs.uk/conditions/periods/starting-periods/"
        ),

        LearnArticle(
            id = "period-at-school",
            title = "What If My Period Starts at School?",
            description = "Simple steps to help you feel prepared at school.",
            category = LearnCategory.FIRST_PERIOD,
            readingTime = 1,
            content = """
                Take a moment to breathe and find a restroom.

                If you have a pad in your bag, you can use it.
                Otherwise, ask a teacher or school nurse for one.

                You can also ask a trusted adult for help if you
                need a change of clothes.

                There is nothing to be embarrassed about.
            """.trimIndent(),
            sourceUrl = "https://www.nhs.uk/conditions/periods/starting-periods/"
        ),

        LearnArticle(
            id = "understanding-period-cramps",
            title = "Understanding Period Cramps",
            description = "Learn about period discomfort and self-care.",
            category = LearnCategory.BODY_FEELINGS,
            readingTime = 1,
            content = """
                Period cramps can happen around the start of
                your period.

                Gentle activities such as walking may help
                some people feel more comfortable.

                You can also try placing a warm water bottle
                wrapped in a towel on your tummy.

                If your pain is severe or worse than usual,
                tell a trusted adult and seek medical advice.
            """.trimIndent(),
            sourceUrl = "https://www.nhs.uk/symptoms/period-pain/"
        )

    )
}