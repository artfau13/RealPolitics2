package com.arthur.realpolitics.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arthur.realpolitics.data.models.AiCountry
import com.arthur.realpolitics.data.models.Country
import com.arthur.realpolitics.data.models.DiplomaticRelation

@Composable
fun DiplomacyScreen(
    country: Country,
    aiCountries: List<AiCountry>,
    relations: List<DiplomaticRelation>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Relações Internacionais",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Gerencie suas relações com outras nações.",
                color = Color(0xFF8B92A8)
            )
        }

        items(aiCountries) { aiCountry ->
            val relation = relations.find { it.countryId == aiCountry.id } ?: return@items
            CountryRelationCard(aiCountry = aiCountry, relation = relation)
        }
    }
}

@Composable
fun CountryRelationCard(
    aiCountry: AiCountry,
    relation: DiplomaticRelation
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2E))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = aiCountry.flagEmoji, fontSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = aiCountry.name,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp
                    )
                    Text(
                        text = aiCountry.ideology.displayName,
                        color = Color(0xFF8B92A8),
                        fontSize = 12.sp
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = relation.status.displayName,
                    fontWeight = FontWeight.Bold,
                    color = relation.status.color,
                    fontSize = 16.sp
                )
                Text(
                    text = "Relação: ${relation.relationValue.toInt()}",
                    color = Color(0xFF8B92A8),
                    fontSize = 12.sp
                )
            }
        }
    }
}
