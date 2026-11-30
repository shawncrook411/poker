# Command Line Poker Odds Calculator

This project calculates Poker odds from the command line, using Texas Hold'em rules. The two languages I chose to write this program in were Python (imperative) and Scala (functional). To the user, the two versions are identical with no difference in user experience or functionality, however there are some differences in the code between the two.

## Running the Project

Clone the repository and the file structure should already be complete. There are two directories, one for each version of the project in the two languages. Both languages entry point is a `main.py`/`main.scala` file
### Python
`python3 python/main.py` OR `cd python/ && python main.py`

### Scala
`scala .` - This can be run from the root directory

Run these commands in the command line to start the program

### Menu   
| Option | Functionality |
|---|---|
| 1 | Odds of finishing with each hand type |
| 2 | Odds of beating one or more opponents |
| 3 | Outs calculator |
| 4 | Run simulated game |
| 5 | Show a random board |
| 0 | Quit |


### Entering Cards

In most options, the interface will ask the user to insert cards. Either for the player, the community cards (board/table), or an opponents cards

Type cards into one single line seperated by spaces, rank then suit. Capitilization does not matter. 

- Ranks: `2`-`10`, `J`/`Q`/`K`/`A`, or `11`-`14`
- Suits: `S`/`C`/`H`/`D`, or `1`-`4` (spade, club, heart, diamond)
- Examples: `AH`, `8D`, `10S`, or `AH KH QH`

- For the player hand, if you leave it blank it will randomize two cards for the player. 
- For the board, you can also type a number 0-5 and it will randomize that many number of cards. 
- For opponents, leave it blank and it will randomize 5 random opponents, or you may type one opponent hand

The calculations can be slow, it tends to take about 5 seconds in the slowest case on my machine so please be patient. 



### Odds of finishing with each hand type 

After inputting the player hand and/or board community cards, the simulator will calculate all possible runouts of the board. Note, max of 5 cards are dealt in Texas Hold'em, so how many combinations varies based on how many cards need to be drawn.

It will then evaluate the best 5 card hand the player could have with each possible runout of the board, and calculate the odds that a player could have any of the following hand types

| Hand Types (in order) | Description | Tie break rules | 
| --- | --- | --- |
| Straight Flush | 5 cards, ranked in a row, all of the same suit | N/A (impossible)
| Four of a Kind | 4 cards of the same rank | If same 4-kind, the highest 5th card wins |
| Full House | 3 cards of the same rank, and a pair of cards of a the same rank | Three-kind matters more, if tied the pair is the tiebreak |
| Flush | 5 cards of the same suit | The highest ranked card in the flush wins|
| Straight | 5 cards, ranked in a row | The highest ranked card wins |
| Three of a Kind (Set) | 3 cards of the same rank | If same 3-kind, the highest 4th and then 5th card wins |
| Two-Pair | 2 pairs of cards of the same rank | Highest pair wins, then lower pair, then highest 5 card |
| Pair | 1 pair of cards of the same rank | Highest pair wins, then highest 3rd, then 4th, then 5th card wins |
| High Card | Whoever has the highest card wins | Highest card to lowest until no longer tied |

For example, if we had `Ace♠` `Ace ♣`, and the board comes out as `Ace ♥` `9♥` `8♥`

Our probability of a High-Card, Pair, Two Pair, Straight, and Straight Flush are all 0%, as there is no possiblity of two cards that could be dealt to give us this hand. We already have a Three of a kind which would beat the lower hands and a straight isn't possible.

Flushes are possible if two more hearts come out, Four of a kind if the last Ace comes out, and Full house if another 9 or 8 comes out (or the last two cards create a pair)

The odds of a Full House would be much higher here than most other hands since we already have the Three of a Kind

Note: This calculator calculates the players hand is one of these types by the final community card. If we see 40% chance of a pair that does NOT mean the player has a 40% chance they pair a card from their hand with the board, it means that that their best 5 card hand contains pair. This could include if the board pairs. 
Even if we can't beat the board with our hand, our hand is still as good as the board


### Odds of beating one or more opponents

This function will let the user input (or randomize) the players hand, the board, and the opponent(s) hand. If we randomize the opponent it will randomize 5 possible opponents, otherwise we can type in a single hand to compare against.

Again, the simulator will calculate all possible remaining runouts of the board and calculate the probability that we win, loss or draw given the current hands and board.


### Outs calculator

Similar to the Odds Calculator, we will input a player hand, board, and opponents. However we MUST have at least the Flop (First 3 cards) on the board or else the calculation is meaningless so we force this behavior.

If the Player is currently behind, it will calculate "Outs" the player has, a single card that would make them tie or beat the opponent if it were to appear on the board.

It will also calculate "Runners" a set of two cards that could be dealt that would create a winning or tied hand for the player. Note: Cards from outs are ommitted

It will then display all of these cards to the user.

### Run simulated game

We can input the player's, board's, and opponent's cards and we will then randomly deal the remaining cards. It will then display who won, and with what evluation the winning hand had (Flush/Straight etc.)

### Show a random board

Simply generates a random board, evaluates the current hands, and prints to the user screen. Mostly just to show functionality.

## Process Part 1

I first completed the poker calculator in Python. I hadn't spent much signifcant time thinking about the design and instead started writing enums, classes and methods that I thought would be useful such as `enum Rank`, `enum Suit`, `class Card`, and `Table`. Once I had basic methods for creating, generating and printing these objects I started creating the menu for the user to interact with and the 5 functions that can be ran from the menu.

The functions also need significant user input, so I created the `get_cards` method which prompts the user to type what cards the player/board/opponent are holding

All functions eventually need to evaluate player hands so I found myself creating a function that takes a list of cards and returns the evaluation using a `enum HandType` to compare against other each to see which evaluation beats another. 

In most of my menu functions I also run all possible combinations of the board, which uses the import itertools.combinations function to return all possible combos which are then combined with the current board state and then passed to the evaluate function, however the different menu functions accomplish these in slightly different ways to accomplish their objective.

I spent a significant time then double checking the calculated result against my own math, online calculators, and observations to ensure correctness. I was able to find a couple errors in some logic, (such as >= vs > issues) and spent some time formatting how I wanted the output printing to look to the user, which took more than I expected just changing the wording, spacing and process for getting user input. In the original version, I prompted the user far too many times, asking how many opponents, if they wanted it randomized, etc. but I was able to make a lot of design decisions by quickly making changes to the python code.

## Process Part 2
Once I had the python version working, I mostly just copied and pasted the python code into scala. Luckily most of the syntax was very similar and just needed to be be rewritten. Thinks like:
 `print()` becomes `println()` 
 `for card in cards:` becomes `(card <- cards)`
 `def __str__():` becomes `override def toString()`

 These were very quick syntax changes. I then slowly went through turning the python code into scala code ensuring that it still compiled at every step. Since I had never used Scala before I spent some time researching the exact syntax for certain ideas, but I very rarely had any issues finding the exact terms I was looking for. 

 Surprisingly, the exact time it took me to write the project in Scala was probably less than half the time it took me to write in Python. I believe this is because I was making very few design descisions. I already knew what I wanted the prompts to took like, that I wanted a singleton Table object that held the cards/deck to be dealt, that I wanted the evaluate function to take any size length of list not specifically 5, etc.

 Most my time was spent just learning the new syntax and making optimizations as I went through. I was also lucky that I had spent some time when writing the Python to create type annotations for all my functions to make it much easier to understand what I was translating.

## Python (Imperative) Advantages

### Singletone Mutable Object - Table
The best advantage that Python gave me was a very simple singleton Table class. I may have implemented it in a slightly non-pythonic manner, by setting all methods to static methods, however the design pattern is the same. There is only ONE table object at a time, and we can simply reset/clear it ever iteration of the menu.

This object has state, is mutable, and can cause side-effects so it is very imperative in nature and doesn't fit cleanly inside an imperative codebase. Scala DOES support `object` singleton classes but if were to rewrite it in Scala in functional way, it would required something like a Stream which returns a new Table object every time we call it and which can then be acted upon.

This would create lots of short-lived version of Table() which significantly would impact performance. In fact, in my original design Table was NOT a singleton and I was creating millions of versions of Table for every iteration when checking combinations of the board. This was very slow, and took almost 2 minutes to calculate at its worst.

### Mutable Counters
I use some Int variables win, chop, and loss as counters that get mutated in `odds_beat_other()`

```
wins = 0
chops = 0
losses = 0
```

I then run through a loop with each combinations of the runout, and these counters are used to tally how many were of each result. This CAN be done in a functional way, by passing these values incremented to successive calls with something like foldl, but felt much simpler just using a loop. 

### Looping
The biggest advantage I had in Python was how easy looping was. Having keywords like `continue` or `break` made getting user input much simpler. I could just break once I had a value that was good instead or continue as soon as I found bad input, without finishing the loop and setting a flag to stop the while

User input has to be very specific and I wanted it to loop indefinitely until the user provided the correct values.

I also had the strange quirk that Scala REQUIRED a return value even in impossible branches. My get_cards() function can NEVER break out of the loop because I use `while (true)` and simply return once I have created the `List[Card]`. However it say a logical branch outside of the loop and I had to put `???` to essentially say this is undefined behavior or unreachable code. I'm not entirely sure why the compiler requires this and can't see that a while(true) can never break, unless the language does support this and I missed it. However I didn't use breaks.

Looping also felt more natural when checking `is_straight()` or `is_flush()` on a `List[Card]`. We could accomplish this with recursion or folding but to simply iterate through each card was the cleanest approach.

### Dynamic Typing

Dynamic Typing is something that not every imperative language has but I was able to use in my `get_cards()` function. This function prints very similar output no matter how it's called but depending on the exact keyword parameters that are set to true will change it's behavior somewhat.

If we are getting the board or the player hand it returns a `List[Card]` however if we are getting the opponents it returns a `List[Player]` that can then get added to the opponents directly. 

We were able to use this function in several places and could get various return types. When translating into Scala I had to break this ability since scala does NOT support polymorphic return types like this and I instead forced it to return a `List[Card]` when getting opponents, and instead the `Table.set_opponents` function seperates them into lists of 2 and creates a Player for every two cards. A simple work around but required some rewriting.

I also had the ability to return `None` for a falsey value in all of my `is_straight()` or `is_four_kind()` functions OR return `List[Int]` for an ordering for tiebreaks. This could have been achieved with an `Option<>` in Scala but the ability to have different return types was useful.


## Scala (Functional) Advantages

### Evaluate Pattern Matching

The largest advantage I found was when I was writing the evaluate function. This was the largest difference I created between the two languages by far. This function takes a list of cards (len 5, 6 or 7 typically but any size works), and returns a HandType enum that can be compared against.

The python version looks like this: 
```
def evaluate(cards: list[Card]):

    if result := is_straight_flush(cards):
        return (HandType.STRAIGHT_FLUSH, result)
    
    if result := is_four_kind(cards):
        return (HandType.FOUR_KIND, result)
    
    if result := is_full_house(cards):
        return (HandType.FULL_HOUSE, result)
    
    if result := is_flush(cards):
        return (HandType.FLUSH, result)
    
    if result := is_straight(cards):
        return (HandType.STRAIGHT, result)
    
    if result := is_three_kind(cards):
        return (HandType.THREE_KIND, result)
    
    if result := is_two_pair(cards):
        return (HandType.TWO_PAIR, result)
    
    if result := is_pair(cards):
        return (HandType.PAIR, result)

    ranks, kinds = get_groups(cards)

    return (HandType.HIGH, ranks[:5])
```
As you can see I had to create seperate functions for each handtype to determine if the cards met each specific pattern. It then returns a `None` or a `ranks` list which tells me the ranks of the cards in the hand in a specfic order that is useful for tiebreaking.

It then returns a tuple containing the HandType option and the list of ranks.

I was actually quite frusterated writing this python code because this was the cleanest solution I could come up with, but it required creating an entire function for every type of hand type which felt bulky and repetitive. Each of these functions also calls get_groups(), which is a function the seperates the cards into the ordering of the ranks based on count, and the counts of each type of ranks in order.

```
    kinds match {
        case _ if straight_flush.isDefined => HandResult(HandType.STRAIGHT_FLUSH, straight_flush.get)

        case 4 :: _ => HandResult(HandType.FOUR_KIND, ranks.take(1) ++ ranks.drop(1).sorted.reverse.take(1))

        case 3 :: n :: _ if n >= 2 => HandResult(HandType.FULL_HOUSE, ranks.take(2)) // We do n >= 2 in case we pass 7 cards and there are 2 sets of 3, rare but happens

        case _ if flush.isDefined => HandResult(HandType.FLUSH, flush.get)

        case _ if straight.isDefined => HandResult(HandType.STRAIGHT, straight.get)

        case 3 :: _ => HandResult(HandType.THREE_KIND, ranks.take(3))

        case 2 :: 2 :: _ => HandResult(HandType.TWO_PAIR, ranks.take(2) ++ ranks.drop(2).sorted.reverse.take(1))

        case 2 :: _  => HandResult(HandType.PAIR, ranks.take(4))

        case _ => HandResult(HandType.HIGH, ranks.take(5))
    }
```
With scala however I was able to do pattern matching on the kinds list directly. The list essentially contains integers which are counts for how many times a specifc rank appeared in the list of cards. If we gave it `A♠` `K♠` `A♣` `K♣` `A♥` `A♦` `Q♦` we should get `[4, 2, 1]` because there are 4 aces, 2 kings, and 1 queen. Note it sorts on the highest count not rank

We can then use pattern matching on this list object directly, if we have a four of a kind, we will have a 4 in the first position. If we have a full house we have a 3 followed by a 2 or 3, if we have two pair we have a 2 followed by a 2 followed by some ones or twos.

We are also able to insert a flush and straight function evaluation in the middle of this match statement for correct ordering.

This CAN be accomplished by if statements in seperate functions like in the python version, but this syntax felt much cleaner and like a perfect example of when to use pattern matching. 

In the case of bad input, or empty/short empty lists it still can just return the highest 5 cards.

This function was great candidate for functional rewriting because it was a pure function, with no side effects and deterministic output.

Note: In Scala, I cannot compare against tuples directly so I actually created a HandResult object that holds the HandType and orderings of ranks which has a compare method instead

### Filter / Map / Distinct / Sorted functions for easier handling

Another large benefit I found of rewriting in scala was the key words I could add to maps and filter
`    var unique = cards.map(c => c.rank).distinct.sorted.reverse`

This was a line of code that I use when creating the list of cards to check for straights. A very simple map that I can just say what I want, I want unique/distinct values, that are sorted in reverse order (high to low)

`    unique = sorted(set([card.rank.value for card in cards]), reverse=True)`

I was able to accomplish something very similar in Python but it felt clunkier and was still done in a functional way. I converted it to a set to only give unique ranks, and list comprehension to create the list of ranks, which then gets passed to the sorted function with arguement reverse=True.

In my evaluate function from earlier I used this bit of cards to get the ranks list and kinds list
```
    val counts = scala.collection.mutable.Map[Int, Int]()

    for (card <- cards) {
        counts(card.rank) = counts.getOrElse(card.rank, 0) + 1
    }

    val groups = counts.toList.sortBy(group => (group._2, group._1)).reverse

    val ranks = groups.map(group => group._1)
    val kinds = groups.map(group => group._2)
```

Again, this is a very functional result. I'm using a Map to create a counter, and then using maps to seperate the groups into two lists, and using sortBy to sort the groups using count-priority instead of rank priority like usual. This was still possible in python using functional techniques, however if I had to create imperative functions to create these two results it would be a slight head-ache.

### Type checking / Pattern matching compiler

This advantage wasn't very evident at first, but having the ability for the type checker to ensure I wasn't missing types was very nice.
In my original `evaluate` function in Scala, I had forgotten to include the cases for three of a kind, since I thought that the full house was covering it already. 

When I wrote my pattern match version I encountered an error and it would not compile since I had a pattern for `[3 :: 2 :: _]` but not `[3 :: _]` essentially (This was before I added a default case at the end, I origianlly had something like `[1 :: _]`)

It was a simple mistake but trying to error check why it was never finding threes of a kind would've been rather difficult. However the compiler noticed it before I even could run the project and gave a warning. It's a small check, and if I had simply written code perfectly on the first try wouldn't have mattered, but it was cool to see. 

## Conclusion

Overall, I saw just how one of the biggest advantages I learned was writting something quickly in Python lets you make decisions about design rather easily. Just having a working prototype that you can get running correctly and checking the logic was very simple. To make changes to my overall design was easy because I am very familiar with the language, and the type checker isn't forcing compliance.

I was able to make decisions about my types as I went, parameters, formatting etc. even if it was a little clunky

When translating it into Scala, I was able to rewrite some sections since I already knew what I wanted the end result to be. I had the skeleton of the program down, and just typed up the function declarations before even creating the functions. 

Because I knew exactly what I wanted out of the evaluate function, and had already rewritten it in Python several times, I was able to create quick and clean version of it Scala using pattern matching. This would've been much longer to do in a language I was unfamiliar with.

I also appreciated the functional ideas for map, filter, etc. as I was dealing with large amounts of combinations and data, and possible lists, these functions were very useful for telling the code what I wanted out of it in simple terms.

Overall, I liked this project a lot and was surprised at how easy it was to write this in Scala. I do believe had I chosen a different language that didn't have as many imperative features I would've had to spend more time translating this project and rewriting, however Scala felt very natural to use both paradigms in the code. 





