package com.lia.assistant.voice

import org.json.JSONArray
import org.json.JSONObject

object LiaToolCatalog {

    private fun functionDecl(
        name: String,
        description: String,
        params: Map<String, String> = emptyMap(),
        required: List<String> = emptyList()
    ): JSONObject {
        val props = JSONObject()
        for ((k, v) in params) {
            props.put(k, JSONObject().put("type", "STRING").put("description", v))
        }
        val parameters = JSONObject()
            .put("type", "OBJECT")
            .put("properties", props)
        if (required.isNotEmpty()) {
            parameters.put("required", JSONArray(required))
        }
        return JSONObject()
            .put("name", name)
            .put("description", description)
            .put("parameters", parameters)
    }

    fun declarations(): JSONArray {
        val array = JSONArray()

        // Music, Volume & RGB Light controls
        array.put(
            functionDecl(
                name = "control_music",
                description = "Controls the phone's music player (play, pause, next song, previous song).",
                params = mapOf("command" to "One of: PLAY, PAUSE, NEXT, PREVIOUS"),
                required = listOf("command")
            )
        )

        array.put(
            functionDecl(
                name = "control_volume",
                description = "Increases, decreases, mutes, or unmutes the phone's media volume.",
                params = mapOf("direction" to "One of: UP, DOWN, MUTE, UNMUTE"),
                required = listOf("direction")
            )
        )

        array.put(
            functionDecl(
                name = "control_rgb_light",
                description = "Controls RGB LED lights using the LotusLamp X app (turns lights ON/OFF or changes colors like Red, Blue, Green, Pink).",
                params = mapOf("action" to "Button label or color name to tap inside LotusLamp X (e.g., ON, OFF, Red, Blue, Green)"),
                required = listOf("action")
            )
        )

        // Base tools
        array.put(
            functionDecl(
                name = "open_app",
                description = "Opens an installed application on the phone by its name.",
                params = mapOf("app_name" to "The name of the app to launch (e.g. YouTube, WhatsApp, Instagram)"),
                required = listOf("app_name")
            )
        )

        array.put(
            functionDecl(
                name = "call_contact",
                description = "Places a voice call to a phone contact by name or direct number.",
                params = mapOf("contact_name" to "The contact name or phone number to call"),
                required = listOf("contact_name")
            )
        )

        array.put(
            functionDecl(
                name = "message_contact",
                description = "Prepares and sends a message to a contact in SMS or WhatsApp.",
                params = mapOf(
                    "contact_name" to "Name or phone number of the recipient",
                    "message" to "Text body of the message",
                    "app" to "Target app: 'whatsapp' or 'sms' (defaults to 'sms')"
                ),
                required = listOf("contact_name", "message")
            )
        )

        array.put(
            functionDecl(
                name = "build_website",
                description = "Launches the Website Forge to design, code, and animate a complete website based on a description.",
                params = mapOf("prompt" to "Detailed description of the website to build"),
                required = listOf("prompt")
            )
        )

        // Screen accessibility tools
        array.put(
            functionDecl(
                name = "read_screen",
                description = "Inspects and returns visible elements, labels, and text on the current screen."
            )
        )

        array.put(
            functionDecl(
                name = "tap_text",
                description = "Taps a visible UI element containing the specified text or label.",
                params = mapOf("text" to "Text or label of the button or element to tap"),
                required = listOf("text")
            )
        )

        array.put(
            functionDecl(
                name = "type_text",
                description = "Types text into the currently focused or active input field.",
                params = mapOf("text" to "Text to type into the active field"),
                required = listOf("text")
            )
        )

        array.put(
            functionDecl(
                name = "scroll_screen",
                description = "Scrolls the current screen forward or backward.",
                params = mapOf("direction" to "Direction to scroll: 'forward' (down) or 'backward' (up)"),
                required = listOf("direction")
            )
        )

        array.put(
            functionDecl(
                name = "go_back",
                description = "Performs the system Back action on the phone."
            )
        )

        array.put(
            functionDecl(
                name = "go_home",
                description = "Performs the system Home action on the phone."
            )
        )

        // Visual Agent Tools
        array.put(
            functionDecl(
                name = "execute_social_media_task",
                description = "Navigates and executes actions on Instagram or Facebook.",
                params = mapOf(
                    "platform" to "Platform: 'INSTAGRAM' or 'FACEBOOK'",
                    "action" to "Action: 'CREATE_POST', 'CREATE_REEL', 'CREATE_STORY', or 'TEXT_POST'",
                    "media_uri" to "Optional local content:// URI of the media to share",
                    "caption" to "Caption or text content for the post",
                    "mode" to "'DRAFT' (prepare only) or 'PUBLISH'",
                    "target_account" to "Optional account handle or name"
                ),
                required = listOf("platform", "action")
            )
        )

        array.put(
            functionDecl(
                name = "social_media_task_control",
                description = "Controls an active social media task.",
                params = mapOf(
                    "command" to "Control command: 'CONFIRM', 'REJECT', 'RESUME', 'CANCEL', or 'STATUS'",
                    "task_id" to "Task ID returned from execute_social_media_task"
                ),
                required = listOf("command", "task_id")
            )
        )

        array.put(
            functionDecl(
                name = "execute_whatsapp_task",
                description = "Performs WhatsApp tasks such as reading chats, sending messages, or muting notifications.",
                params = mapOf(
                    "action" to "Action: 'READ_UNREAD', 'SEND_MESSAGE', 'READ_CHAT', 'SEARCH_CHAT', 'MUTE_CHAT', 'UNMUTE_CHAT'",
                    "contact_name" to "Name of contact",
                    "phone_number" to "Optional phone number",
                    "message" to "Message body if sending",
                    "query" to "Search query if searching"
                ),
                required = listOf("action")
            )
        )

        array.put(
            functionDecl(
                name = "whatsapp_task_control",
                description = "Controls or confirms an active WhatsApp task.",
                params = mapOf(
                    "command" to "Control command: 'CONFIRM', 'REJECT', 'CANCEL', or 'STATUS'",
                    "task_id" to "Task ID"
                ),
                required = listOf("command", "task_id")
            )
        )

        return array
    }
}
