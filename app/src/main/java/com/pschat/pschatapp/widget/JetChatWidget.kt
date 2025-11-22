package com.pschat.pschatapp.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import com.pschat.pschatapp.data.DemoData
import com.pschat.pschatapp.widget.composables.MessagesWidget

class JetChatWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                MessagesWidget(DemoData.demoMessages.toList())
            }
        }
    }
}
