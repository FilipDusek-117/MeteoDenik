package cz.utb.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.utb.meteodenik.ui.detail.DetailObrazovka
import cz.utb.meteodenik.ui.hledani.HledaniObrazovka
import cz.utb.meteodenik.ui.mesta.SeznamMestObrazovka
import cz.utb.meteodenik.ui.provider.ProviderTestObrazovka

// The only place that knows the NavController; screens receive plain lambdas.
@Composable
fun MeteoDenikNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Seznam) {
        composable<Seznam> {
            SeznamMestObrazovka(
                onMestoKliknuto = { id ->
                    navController.navigate(Detail(mestoId = id)) {
                        launchSingleTop = true   // a double tap must not push the detail twice
                    }
                },
                onPridatMesto = {
                    navController.navigate(Hledani) { launchSingleTop = true }
                },
                onProviderTest = {
                    navController.navigate(ProviderTest) { launchSingleTop = true }
                }
            )
        }
        composable<Detail> {
            DetailObrazovka(
                onZpet = { navController.popBackStack() }
            )
        }
        composable<Hledani> {
            HledaniObrazovka(
                onMestoPridano = { navController.popBackStack() },   // back to the list with the new city
                onZpet = { navController.popBackStack() }
            )
        }
        composable<ProviderTest> {
            ProviderTestObrazovka(
                onZpet = { navController.popBackStack() }
            )
        }
    }
}
