package com.orion.quickutils.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orion.quickutils.R
import com.orion.quickutils.ui.theme.QuickUtilsTheme

@Composable
fun ExpandableItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expandableContent: @Composable (() -> Unit)? = null,
    expandedState: Boolean = false,
) {
    var expanded by remember { mutableStateOf(expandedState) }
    val rotationState by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f, label = "Rotation"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(24.dp),
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { if (expandableContent != null) expanded = !expanded }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onClick,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
            if (expandableContent != null) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_expand_more),
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    modifier = Modifier.rotate(rotationState)
                )
            }
        }
        if (expandableContent != null) {
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                HorizontalDivider()
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .paddingFromBaseline(40.sp)) {
                    expandableContent()
                }
            }
        }
    }
}

@Composable
fun ExpandableContentSwitch(
    title: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpandableItemPreview() {
    QuickUtilsTheme {
        ExpandableItem(
            title = "Test Item",
            onClick = {},
            expandableContent = {
                ExpandableContentSwitch(
                    title = "Check it",
                    isChecked = true,
                    onCheckedChange = {}
                )
                ExpandableContentSwitch(
                    title = "Check it 2",
                    isChecked = false,
                    onCheckedChange = {}
                )
            },
            expandedState = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpandableItemPreview2() {
    QuickUtilsTheme {
        ExpandableItem(
            title = "Test Item",
            onClick = {},
            expandableContent = {},
            expandedState = false
        )
    }
}
