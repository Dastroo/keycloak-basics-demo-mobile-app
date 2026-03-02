package com.reply.fincon.keycloak_basics_demo_mobile_app

import android.net.Uri
import androidx.core.net.toUri

public const val CLIENT_ID: String = "keycloak-basics-demo-mobile-app"
public val REDIRECT_URI: Uri = "com.reply.fincon.keycloak-basics-demo-mobile-app:/callback".toUri()
public const val CODE_CHALLENGE_METHOD: String = "S256"