-----CIS 183 Shut the Box-------
-------by David Sargent---------
--------------------------------

Create a user, and login as said user.
The game rules are:
Roll 2 Dice, if 7 - 12 is flipped, then roll 1 Dice; Tap Buttons that add up to the roll.
Roll again until no tiles can be selected.
Lowest score is the goal.

MAIN-PAGE
---------------
Register - Create a unique email, with a password. Defined by first name and last name.
Login - Enter an email, and password. Error flag if wrong. 
[Dummy Data Example: user: cwilson@email.com | password: password]

After Login:
The Game begins, and can press other buttons to go to other views, Scores to filter [see Filter], 
Profile to allow the logged in user to edit their details and update their details in the database,
[First name, last name, password, but not email for data integrity]
Log out returns back to login page.

Once Game Over or Score = 0 the score is saved to the database and the Roll button switches to "New Game".

FILTER:
When on this screen you can filter the database on three filter-types. They are best scores, under 10 points, search by email.
Results are on a simple formatted string for display.
-------------------
Issues / Learning:
Intent flags to prevent null user sessions from android's back button (Intent.FLAG_ACTIVITY_NEW_TASK [Ref. 1] | Intent.FLAG_ACTIVITY_CLEAR_TASK [Ref. 2])

---------------------
References:
Ref. 1: https://developer.android.com/reference/android/content/Intent#FLAG_ACTIVITY_NEW_TASK
Ref. 2: https://developer.android.com/reference/android/content/Intent#FLAG_ACTIVITY_CLEAR_TASK