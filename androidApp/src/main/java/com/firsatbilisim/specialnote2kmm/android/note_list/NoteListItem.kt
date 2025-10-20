package com.firsatbilisim.specialnote2kmm.android.note_list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.firsatbilisim.specialnote2kmm.domain.model.NoteModel
import com.firsatbilisim.specialnote2kmm.utils.DateTimeUtil

@Composable
fun NoteListItem(
    noteModel: NoteModel,
    onNoteClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(noteModel.colorHex))
            .clickable {
                noteModel.id?.let { nonNullableId ->
                    onNoteClick(nonNullableId)
                }
            }
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = noteModel.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = noteModel.content,
                fontWeight = FontWeight.Light,
                fontSize = 18.sp,
                color = Color.DarkGray,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))

            Text(
                text = DateTimeUtil.formatNoteDate(noteModel.createdAt),
                color = Color.Black,
                fontSize = 14.sp,
                modifier = Modifier.align(Alignment.End)
            )

            // Hatırlatıcı ikonu ve bilgisi
            if (noteModel.reminderTime != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Hatırlatıcı Ayarlandı",
                        modifier = Modifier.size(20.dp),
                        colorFilter = ColorFilter.tint(Color.Black)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = noteModel.reminderTime?.let { DateTimeUtil.formatNoteTime(it) } ?: "",
                        color = Color.Black,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}