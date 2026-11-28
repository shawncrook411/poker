import scala.collection.mutable


def odds_make_combo() : Unit = {
    var board: List[Card] = List()
    var done = false

    while (!done) {
        try {
            val hand = get_cards(playerHand=true)
            Table.add_player_hand(hand)

            val board = get_cards(board=true)
            Table.set_board(board)

            done = true

        } catch {
            case e: Exception => ()
        }
    }

    Table.show()

    print("\nCalculating... Please be patient...\n")

    val remaining = Table.remaining().cards
    val counts = Array.fill(9)(0)
    var total = 0

    val need = 5 - Table.board.length

    for (runout <- remaining.combinations(need)) {
        val cards = Table.community() ++ runout
        val result = evaluate(cards)

        counts(result.handType) += 1
        total += 1
    }

    for (h <- 8 to 0 by -1) {
        val percent = counts(h).toDouble / total * 100
        println(f"${HAND_LABELS(h)}%-16s$percent%8.3f%%")
    }
}

def odds_beat_other() : Unit = {
    var board: List[Card] = List()
    var done = false

    while(!done) {
        try {
            val hand = get_cards(playerHand=true)
            Table.add_player_hand(hand)

            board = get_cards(board=true)
            Table.set_board(board)

            val opponents = get_cards(opponents=true)
            Table.add_opponents(opponents)

            done = true

        } catch {
            case e: Exception => println("Invalid input, pleae try again")
        }
    }

    println("\nCalculating... Please be patient...\n")

    Table.show()

    val remaining = Table.remaining().cards.toList

    val need = 5 - board.length

    var wins = 0
    var chops = 0
    var losses = 0

    for (runout <- remaining.combinations(need)) {

        val player = evaluate(Table.community() ++ runout)

        var opponentBest : HandResult = null

        for (opponent <- Table.opponents) {

            val result = evaluate(Table.community(opponent) ++ runout)

            if (opponentBest == null || result.compare(opponentBest) > 0) {
                opponentBest = result
            }
        }

        if (player.compare(opponentBest) > 0) {
            wins += 1
        } else if (player.compare(opponentBest) < 0) {
            losses += 1
        } else {
            chops += 1
        }
    }

    val total = wins + chops + losses

    println()
    println(f"Total Wins:    $wins%-16d %%: ${wins.toDouble / total * 100}%8.3f%%")
    println(f"Total Lossess: $losses%-16d %%: ${losses.toDouble / total * 100}%8.3f%%")
    println(f"Total Draws:   $chops%-16d %%: ${chops.toDouble / total * 100}%8.3f%%")
}

def outs_calculator() : Unit = {
    var board: List[Card] = List()
    var done = false

    while (!done) {
        try {
            val hand = get_cards(playerHand=true)
            Table.add_player_hand((hand))

            board = get_cards(board=true)
            Table.set_board(board)

            if (board.length < 3) {
                print("Can only calculate outs after the Flop (first three cards), Sorry!")
                print("Please input cards for the board")
            }

            val opponents = get_cards(opponents=true)
            Table.add_opponents(opponents)

            done = true
        } catch {
            case e: Exception =>
                println("Invalid input, please try again")
        }
    }

    Table.show()

    print("\nCalculating... Please be patient...\n")

    val remaining = Table.remaining().cards

    val need = 5 - board.length

    var outs = Set[Card]()
    var runners = Set[List[Card]]()

    val player = evaluate(Table.community())

    var opponent_best : HandResult = null

    for (opponent <- Table.opponents) {
        val opponent_cards = Table.community(opponent)

        val result = evaluate(opponent_cards)

        if (opponent_best == null || result.compare(opponent_best) > 0) {
            opponent_best = result
        }
    }

    var for_player = true

    if (player.compare(opponent_best) > 0) {
        print("Player is already ahead, calculating outs for opponents instead")
        for_player = false
    }

    for (runout <- remaining.combinations(1)) {
        val cards = Table.community() ++ runout
        val player = evaluate(cards)

        opponent_best = null

        for (opponent <- Table.opponents) {
            val opponent_cards = Table.community(opponent) ++ runout

            val result = evaluate(opponent_cards)

            if (!for_player && result.compare(player) > 0) {
                outs += runout(0)
            }

            if (opponent_best == null || result.compare(opponent_best) >= 0) {
                opponent_best = result
            }
        }

        if (for_player && player.compare(opponent_best) >= 0) {
            outs += runout(0)
        }
    }

    if (need == 2) { 
        for (runout <- remaining.combinations(2)) {

            if (!(outs.contains(runout(0)) 
               || outs.contains(runout(1))
               )) {

                val cards = Table.community() ++ runout
                val player = evaluate(cards)

                opponent_best = null

                for (opponent <- Table.opponents) {
                    val opponent_cards = Table.community(opponent) ++ runout

                    val result = evaluate(opponent_cards)

                    if (!for_player && result.compare(player) > 0) {
                        runners += List(runout(0), runout(1))
                    }

                    if (opponent_best == null || result.compare(opponent_best) > 0) {
                        opponent_best = result
                    }
                }

                if (for_player && player.compare(opponent_best) >= 0) {
                    runners += List(runout(0), runout(1))
                }
            }
        }
    }

    if (for_player) {
        println("\t**** Outs for Player to become ahead *****")
    } else {
        println("\t**** Outs for Player to become behind *****")
    }

    for (card <- outs) {
        print(s"${card} ")
    }

    if (need == 2) {
        if (for_player) {
            println("\n\t**** Running outs for Player to become ahead ****")
        } else {
            println("\n\t**** Running outs for Player to become behind ****")
        }

        for (runout <- runners) {
            var str = "["
            for (card <- runout) {
                str += s"${card} "
            }
            str += "]\t"
            println(str)
        }
    }
}

def run_game() : Unit = {
    var board: List[Card] = List()
    var done = false

    while (!done) {
        try {
            val hand = get_cards(playerHand=true)
            Table.add_player_hand(hand)

            board = get_cards(board=true)
            Table.set_board(board)

            val opponents = get_cards(opponents=true)
            Table.add_opponents(opponents)

            done = true
        } catch {
            case e: Exception => 
                println("Invalid input, please try again")
        }
    }

    println("Let the game begin!\n")

    val need = 5 - board.length

    Table.set_board(
        board ++ Table.deal(need)
    )

    val cards = Table.community()
    val player = evaluate(cards)

    var win = true
    var draw = false

    var result : HandResult = null

    for (opponent <- Table.opponents) {
        val opponent_cards = Table.community(opponent)
        result = evaluate(opponent_cards)

        if (result.compare(player) == 0 && win == true) {
            draw = true
        }

        if (result.compare(player) > 0) {
            win = false
            draw = false
        }
    }

    Table.show()

    if (draw) {
        println(s"Player has choppped the pot with a ${HAND_LABELS(player.handType)}")
        return
    }

    if (win) {
        println(s"Congrats! You have won! You had a ${HAND_LABELS(player.handType)}")
        return
    }

    println(s"Sorry, you have lost... Your opponent has a ${HAND_LABELS(result.handType)} and you only had a ${HAND_LABELS(player.handType)}")
    return
}   
