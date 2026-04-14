package com.example.pocketpt.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pocketpt.data.Exercise



@Composable
fun ExerciseCard(
    exercise: Exercise,
    onSelectExercise : (Exercise) -> Unit
){
    var i : Int = 1
    Card(
        shape = RoundedCornerShape(5.dp),
        modifier = Modifier.padding(16.dp, end = 16.dp,
            top = 5.dp, bottom = 5.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiary
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ){
        Row(
            modifier = Modifier.padding(16.dp)
                .clickable{onSelectExercise(exercise)}
            , verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ){
            Column(
                modifier = Modifier.weight(1.5f)
            ) {
                Row(
                    modifier = Modifier.padding(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(exercise.name,
                        style = TextStyle(fontSize = 20.sp),
                        modifier = Modifier.weight(1.0f))
                }
                while(i <= exercise.sets){
                    Row(
                        modifier = Modifier.padding(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Text(i.toString() + "   "
                                + exercise.weight.toString() + "lbs,  "
                                + exercise.reps.toString() + " reps",
                            style = TextStyle(fontSize = 18.sp),
                            modifier = Modifier.weight(1.0f))
                    }
                    i++

                }
                /*
                Row(
                    modifier = Modifier.padding(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Text(exercise.sets.toString() + " Sets for "+ exercise.reps.toString() + " reps",
                        modifier = Modifier.weight(1.0f))

                }
                *
                 */
            }
            /*
            Column(
                modifier = Modifier.weight(1.0f),
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Row(
                    modifier = Modifier.padding(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Text("Weight:", modifier = Modifier.weight(1.0f))
                    Text(exercise.weight.toString(), modifier = Modifier.weight(1.0f))
                }

            }

             */
        }

    }
}