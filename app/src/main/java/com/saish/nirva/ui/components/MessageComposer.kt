package com.saish.nirva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.saish.nirva.R
import com.saish.nirva.ui.theme.*

@Composable
fun MessageComposer(value: String, onChange: (String) -> Unit, placeholder: String,
                    canSubmit: Boolean, onSend: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    val enabled = canSubmit && value.isNotBlank()
    Row(
        Modifier.fillMaxWidth().background(SecondarySurface, shape).border(1.dp, Border, shape)
            .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value, onValueChange = onChange, maxLines = 4,
            modifier = Modifier.weight(1f).semantics { contentDescription = placeholder },
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = PrimaryText),
            cursorBrush = SolidColor(Accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (enabled) onSend() }),
            decorationBox = { field ->
                Box(Modifier.heightIn(min = 48.dp).padding(end = 8.dp), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Text(placeholder, color = SecondaryText, style = MaterialTheme.typography.bodyLarge)
                    field()
                }
            }
        )
        val description = stringResource(R.string.send_question)
        IconButton(onClick = onSend, enabled = enabled, modifier = Modifier.size(48.dp)
            .semantics { contentDescription = description }) {
            Box(Modifier.size(40.dp).background(if (enabled) Accent else Border, CircleShape),
                contentAlignment = Alignment.Center) {
                NirvaMark(Mark.Send, Modifier.size(20.dp), if (enabled) Background else MutedText)
            }
        }
    }
}
