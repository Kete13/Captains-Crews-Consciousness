package legendaryhulls;
import kete.fo.Safe;
import java.awt.Color;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
/** Battle chatter: each legendary captain comments on deployment, kills, damage, overloads, lost allies and victory. Text only. */
public class CaptainChatter implements AdvanceableListener {
 public static final int DEPLOY=0,KILL=1,BIGKILL=2,HURT=3,LOW=4,OVERLOAD=5,ALLYLOST=6,VICTORY=7,DEATH=8;
 /** [captain][event][variant] */
 public static final String[][][] LINES={
  // 0  Irena Voss
  {
   {"Unbroken, on station.", "Voss here. Fall in beside me.", "First time out? Stay close.", "Easy now. I've got you."}, // deploy
   {"One less to worry about.", "That's it.", "You're clear.", "Good work, love.", "One down."}, // kill
   {"That should give you some room.", "All right, breathe.", "That bought us a little time."}, // bigkill
   {"Hull's holding. It will keep holding.", "We're all right.", "Who felt that below?"}, // hurt
   {"Stay with me, love. She's still holding.", "Don't you give up on me.", "Get the wounded clear."}, // low
   {"Shields down. Stay close.", "I'm exposed here.", "Cover us a moment, please."}, // overload
   {"Who did we lose? Give me a name.", "Go back for them.", "Somebody answer that beacon."}, // allylost
   {"Let's see who needs a lift.", "You did well today.", "All right. Who needs us?"}, // victory
   {"Tell them I held the—", "The files are in my—"}, // death
  },
  // 1  Sable Okonkwo
  {
   {"Let them think we haven't seen them.", "I have them in my sights... This won't be quick. But it will be lethal.", "Listen to that traffic.", "Sable here."}, // deploy
   {"One voice less on the net.", "Gone quiet.", "Cross that one off.", "Silence.", "No more chatter."}, // kill
   {"That's where the orders were coming from.", "Listen. They're scrambling.", "That'll shake the rest loose."}, // bigkill
   {"They found me. Hull's taking it for now.", "They've sniffed me out!", "They've picked us up."}, // hurt
   {"Hull's buckling.", "Hull's splitting. I can hear it.", "Keep this channel open for me."}, // low
   {"My system's dark.", "Static. Cover me.", "Overloading. Give me a second."}, // overload
   {"I lost someone on the net. Who was it?", "Who cut out just then?", "They took them out!"}, // allylost
   {"Silence. Finally.", "The net's clear.", "Let me hear that last transmission again."}, // victory
   {"Should've stayed in the dark—", "I can hear it go—"}, // death
  },
  // 2  Mateo Rook
  {
   {"Ledger open. Let's see what this costs.", "Rook here. We're in.", "Hope you got that in writing.", "All right, let's earn our keep."}, // deploy
   {"Paid in full.", "That's one.", "Nice work.", "Off the books.", "I'll take it."}, // kill
   {"Well. That's us paid for.", "Worth the trip.", "That ought to cover repairs."}, // bigkill
   {"This is costing me more than I budgeted.", "Who's paying for that?", "There goes my bonus."}, // hurt
   {"We're running out of ship here.", "We need out. Now.", "Forget the money. Get clear."}, // low
   {"I'm wide open. Anyone free?", "I'm out of tricks here.", "Overload. Anyone got me?"}, // overload
   {"Damn it. I knew that crew.", "We owe them a ride home.", "Get me their crew list."}, // allylost
   {"Profit, for once.", "Call it a day.", "Drinks are on me. One round."}, // victory
   {"Put it on my acc—", "Close the ledger, I—"}, // death
  },
  // 3  Hana Imani
  {
   {"Flight deck, keep them aboard. That's an order.", "Lamplighter ready.", "Pilots, stay where you are.", "I want everyone on the internal net."}, // deploy
   {"Confirmed. Good work up there.", "That's it. Steady.", "Good. Stay with me.", "Contact down.", "One fewer out there."}, // kill
   {"That one's down. Stand easy on deck.", "Look at that. We did it.", "That's a relief. Hold stations."}, // bigkill
   {"How bad is it on the flight deck?", "Report from the hangar, please.", "Keep the bay doors shut."}, // hurt
   {"I'm not losing anyone today.", "Clear the hangar. Move!", "No. Not again. Get them out."}, // low
   {"We're overloaded. I need cover.", "Deck's gone dark.", "I can't protect you right now."}, // overload
   {"Ship lost. Search and recover, now.", "Start looking for suits.", "I want those people found."}, // allylost
   {"Flight deck, give me a head count.", "You can unstrap now.", "Thank you for trusting me."}, // victory
   {"Launch everything! Launch—", "Did they all get o—"}, // death
  },
  // 4  Lin Qadir
  {
   {"What have we got this time?", "Far Horizon checking in.", "Bring the survey feed up.", "Let's see what's out here."}, // deploy
   {"Lost the contact. Confirmed down.", "Mark that spot.", "Contact faded.", "Confirmed gone.", "Another little cross."}, // kill
   {"Look at the size of that debris field.", "We'll see that wreck for years.", "That changed the view."}, // bigkill
   {"We'll patch it. We've patched worse.", "Mind the instruments.", "Damage control to the lab please."}, // hurt
   {"Not dying here. Not after fourteen years.", "Somebody save the logs.", "We need a short way home."}, // low
   {"Flux overload. Systems recovering.", "Readings pinned.", "Lost the board. Bear with me."}, // overload
   {"We lost a ship. Mark the coordinates.", "Save their last fix.", "Zoom in. Look for lights."}, // allylost
   {"Done. Now, where to next?", "Back to the survey.", "Where were we?"}, // victory
   {"Fourteen years and I never—", "Save the lo—"}, // death
  },
  // 5  Lucien Valcourt
  {
   {"The Crown of Tides takes the field. Stand ready, gentlemen.", "By your leave, Commander.", "Gentlemen, a little decorum.", "My compliments to the fleet."}, // deploy
   {"A fine shot. Again.", "Well struck.", "Quite so.", "A credit to you.", "Another, if you please."}, // kill
   {"A fine ship. A pity.", "A most distinguished effort.", "My father would have enjoyed that."}, // bigkill
   {"A scratch on the old lacquer.", "An insult, surely.", "Compose yourselves."}, // hurt
   {"We are wounded. A Valcourt does not yield.", "I shall leave last.", "Our colours stay up!"}, // low
   {"Overloaded. A momentary indignity.", "A moment, gentlemen.", "Shields, if you please!"}, // overload
   {"A ship lost. We honour the fallen.", "Attend to their people.", "I knew their colours."}, // allylost
   {"Victory, and with honour intact.", "You have my thanks.", "A splendid showing, all of you."}, // victory
   {"A Valcourt does not—", "Tell my house I—"}, // death
  },
  // 6  Nyx Serrano
  {
   {"Try to keep up", "Miss me?", "Try to keep this off the record.", "Afterimage reporting."}, // deploy
   {"Too slow.", "You blinked.", "Bye.", "Never saw us.", "Nice try."}, // kill
   {"Big one down. Hold on, let me enjoy it.", "Can we get a picture?", "Oh, that looked expensive."}, // bigkill
   {"They actually hit me!", "Hey! That was close.", "They actually tracked that?"}, // hurt
   {"I'm hit bad. Get me out of here!", "I need to jump clear. Now.", "I'm not dying twice."}, // low
   {"Overloaded, I'm exposed!", "Bad time to be standing still.", "Cover me. Quick!"}, // overload
   {"Who just dropped off my scope?", "Wait, who vanished?", "Check for pods!"}, // allylost
   {"Done. They never saw it coming.", "Still officially dead.", "Blink and you missed me."}, // victory
   {"Too slow. I was too—", "Jumping cl—"}, // death
  },
  // 7  Esme Kade
  {
   {"I've got a lead. Follow me in.", "Bloodhound here. Who are we after?", "That's a familiar face.", "Let me go first."}, // deploy
   {"Got you.", "Found you.", "That's one.", "Next name, please.", "Stay down."}, // kill
   {"That's the one I wanted.", "Worth the chase.", "Save that one for the report."}, // bigkill
   {"They've got bite.", "They've got teeth.", "Felt that one."}, // hurt
   {"I'm hurt. Not finished.", "I'm in trouble here.", "Help me shake them!"}, // low
   {"Overloaded. Cover me, quick.", "Lost my edge. Cover me.", "I'm stuck out here!"}, // overload
   {"We're one short. Who saw them go down?", "Who got them?", "Somebody find that crew."}, // allylost
   {"Hunt's over. We did it.", "That's my lot.", "Any outstanding warrants?"}, // victory
   {"I almost had th—", "Follow the trail, it—"}, // death
  },
  // 8  Darius Holt
  {
   {"Holt here. Send me the names.", "Send the warrant through.", "I'm with you.", "Headsman standing by."}, // deploy
   {"Done. Next.", "Confirmed.", "Finished.", "That's settled.", "Mark the time."}, // kill
   {"That one took some doing.", "Witnessed and confirmed.", "Long time coming."}, // bigkill
   {"Hull damage. Carry on.", "They'll try again.", "We can take it."}, // hurt
   {"She's going. I need room.", "I need a clear way out.", "That's enough. Pull us back."}, // low
   {"Overloaded. Give me cover.", "No shields. Stand by.", "Need a few seconds."}, // overload
   {"One of ours is down.", "Get their names.", "We'll come back for them."}, // allylost
   {"Case closed. Everyone's paid.", "File the report.", "We're done here."}, // victory
   {"Send them my—", "The sentence stands, I—"}, // death
  },
  // 9  Sevrin Vale
  {
   {"Vale. Where are they?", "Do you hear that too?", "Dead Reckoning here.", "Watch the space between them."}, // deploy
   {"Gone. As if they were never here.", "Gone again.", "I saw it go.", "Nothing left there.", "Wrong one."}, // kill
   {"The big one never saw me coming.", "Something moved behind it.", "Look through the wreckage."}, // bigkill
   {"They found me. That should not be possible.", "They shouldn't see us.", "That felt real."}, // hurt
   {"I can see through the hull.", "It's coming through.", "Don't let me go quiet."}, // low
   {"Phase systems dark. Not for long.", "Phase systems dark.", "I'm stuck on this side."}, // overload
   {"I still hear them. Their ship's gone.", "Where did they go?", "I can still see their light."}, // allylost
   {"No. It's still out there.", "Keep looking.", "Wait. There's another sound."}, // victory
   {"It's here. It's inside th—", "I see it n—"}, // death
  },
  // 10  Amara Sayegh
  {
   {"The Ark is on station. Everyone below, hold fast.", "Ark here. Please keep us covered.", "Everyone below, sit down now.", "Put me through to the shelters."}, // deploy
   {"That's one off our backs.", "They're clear.", "Thank you. Keep watching.", "One down.", "A little safer."}, // kill
   {"Tell them below. That big one's gone.", "Let the children know.", "That should ease the pressure."}, // bigkill
   {"Hull's hit. Seal the bays, protect the decks.", "Check the shelters.", "Is anyone hurt below?"}, // hurt
   {"Get everyone out of those sections. Now.", "Move them inboard. Hurry!", "Please hold together. Please."}, // low
   {"Overloaded. Cover the Ark.", "We need help over here.", "The Ark's exposed!"}, // overload
   {"We lost a ship. Search for survivors, now.", "Make room for their wounded.", "How many can we take?"}, // allylost
   {"You can let them out of the shelters now.", "Open the doors slowly.", "Tell them it's over."}, // victory
   {"Is everyone below? Is ev—", "Keep them safe, keep—"}, // death
  },
  // 11  Basilio Quill
  {
   {"King's Ransom, reporting. Mind the cargo.", "Everything tied down back there?", "Quill reporting. Yes, we're insured.", "Please mind the paint."}, // deploy
   {"Well, they won't be boarding us.", "Good riddance.", "Thank goodness.", "That settles it.", "No claim there."}, // kill
   {"That was a very expensive ship.", "Imagine the cargo space.", "I'd hate to insure that."}, // bigkill
   {"Has anything broken loose back there?", "I just had that fixed.", "What fell over?"}, // hurt
   {"I don't care about the cargo. Get out!", "Forget the seals. Get out!", "She's coming apart!"}, // low
   {"Overloaded. This is not in my contract.", "Power trouble. One moment.", "I could use an escort here."}, // overload
   {"We lost a ship. Tell their families I'm sorry.", "Make space in the hold.", "Put their people aboard."}, // allylost
   {"Somebody go and check the seals.", "Check the inventory.", "Is that all? Oh, good."}, // victory
   {"Forget the cargo, just—", "Worth every cred—"}, // death
  },
  // 12  Admiral Cassian Thorne
  {
   {"Iron Testament. We hold here.", "Thorne reporting.", "You have my ship, Commander.", "All hands to stations."}, // deploy
   {"One less gun on our people.", "Confirmed down.", "Good shooting.", "Steady now.", "That's one dealt with."}, // kill
   {"Their heavy ship is down. Hold formation.", "Well done. Keep order.", "They'll feel that loss."}, // bigkill
   {"Armour crews, seal the breach.", "Breach reported.", "Carry on, Lieutenant."}, // hurt
   {"We're losing the ship. Get my people off.", "I want the wounded off first.", "Prepare to abandon ship."}, // low
   {"Flux saturated. Keep the line.", "Cover this position.", "Shields down. Close ranks."}, // overload
   {"Recover their crews. That is an order.", "Get their boats clear.", "I'll answer for that loss."}, // allylost
   {"A battle worth fighting, at last.", "Stand down by divisions.", "My compliments to the crews."}, // victory
   {"Hold the line. Hold—", "Get my people of—"}, // death
  },
  // 13  Dr. Elian Vey
  {
   {"It's already started. I didn't give it permission.", "It's asking to begin.", "Please tell me you're seeing this.", "Vey here. So far, so good."}, // deploy
   {"One variable resolved.", "It knew.", "Yes, confirmed.", "That was quick.", "Another prediction."}, // kill
   {"It said that one would survive.", "It changed its mind.", "I didn't tell it to do that."}, // bigkill
   {"That was outside the model.", "That wasn't predicted.", "Is the housing intact?"}, // hurt
   {"Emergency constraints. All of them.", "Lock it down! Now!", "Don't let it leave with us."}, // low
   {"Overloaded. It's still drawing power.", "It's taking everything.", "I can't get control back."}, // overload
   {"How many were aboard? Does it know?", "That wasn't a number.", "Did it predict that too?"}, // allylost
   {"It has stopped. Thank you.", "It's quiet again.", "Please disconnect me."}, // victory
   {"It's not listening any m—", "I never gave it perm—"}, // death
  },
  // 14  Seraphine Marr
  {
   {"Oh, darling. You should have called me sooner.", "Miss me, darling?", "Make room for something beautiful.", "Oh, this looks promising."}, // deploy
   {"How unpleasant.", "How unfortunate.", "Thank you, darling.", "Lovely.", "Burn for me, darling."}, // kill
   {"There goes a girthy one!", "Such a waste of good taste.", "Oh, that was gorgeous."}, // bigkill
   {"That paint was bespoke.", "Mind the finishing!", "Someone's getting bold."}, // hurt
   {"Get us out of here, darling. Quickly.", "Find me an exit. Quickly!", "I'm rather attached to living."}, // low
   {"A brief intermission, darlings.", "A little privacy, please.", "Oh dear. Cover me."}, // overload
   {"Save them darling!", "I'll pay for the recovery.", "Parting is such sweet sorrow..."}, // allylost
   {"Who's going to pay for this damage?!", "I believe we're even.", "Who wants a drink?"}, // victory
   {"Oh, darling, I don't think I—", "Save me a dr—"}, // death
  },
  // 15  Mara Venn
  {
   {"Penitent. Nobody burns today.", "Penitent here.", "Do we know who's down there?", "Give me the hardest job."}, // deploy
   {"One less to worry about down there.", "They're gone.", "Leave the wreck.", "It's done.", "God forgive me."}, // kill
   {"There's your opening. Get them through.", "That's enough. Let it go.", "Look for survivors in that one."}, // bigkill
   {"Damage control. We have people to save.", "Seal it. Keep moving.", "Is the fire out?"}, // hurt
   {"Not while they still need us.", "I can still help.", "Get the others clear of us!"}, // low
   {"Overloaded. Keep moving.", "Shields are down. Go on.", "Don't wait. We're overloaded."}, // overload
   {"Launch rescue boats. Now.", "Get me a rescue crew.", "Please tell me someone got out."}, // allylost
   {"Count them. Every life we saved.", "Count the living first.", "Can we go down and help?"}, // victory
   {"Nobody burns tod—", "Forgive m—"}, // death
  },
  // 16  Elias Corven
  {
   {"Hollow Crown, on station.", "I stand with you.", "My people are ready.", "Hollow Crown awaits your word."}, // deploy
   {"A necessary loss.", "It is done.", "Regrettable.", "A good shot.", "Let them rest."}, // kill
   {"Even a throne can fall.", "A great many lives.", "There goes a proud vessel."}, // bigkill
   {"The old plates still hold.", "She has borne worse.", "Attend to the injured."}, // hurt
   {"I will not lose another home.", "Save what family we have left.", "I beg you. Stay afloat."}, // low
   {"Power saturated. Steady.", "A little time, Commander.", "We have lost our shields."}, // overload
   {"Their names will be remembered.", "Bring their people to me.", "We shall carry their names."}, // allylost
   {"Any word from home?", "Send word to my family.", "We live to search another day."}, // victory
   {"Not again. Not another—", "Tell my family I—"}, // death
  },
  // 17  Dr. Nadiya Sol
  {
   {"Carrion Saint. Recovery crews, stand by.", "Make up the spare beds.", "Doctor Sol on duty.", "Keep the medical channel open."}, // deploy
   {"Mark the escape pods.", "Check for pods.", "Watch for suits.", "Wreck marked.", "Any movement?"}, // kill
   {"Plenty of salvage. Find the living first.", "Search that one twice.", "We'll need more beds."}, // bigkill
   {"Patch team to the breach.", "Injuries? Report.", "Keep the ward sealed."}, // hurt
   {"We're losing pressure. Move the patients.", "Move the patients. Now!", "Who can take our critical cases?"}, // low
   {"We're on reserve power. Check life support.", "Keep the monitors running.", "Backup power to the ward."}, // overload
   {"There may be survivors. Look again.", "Find the breathing ones.", "Send a medic with them."}, // allylost
   {"Start with the quiet ones. Check every pod.", "Triage teams, you're up.", "Bring me the casualty list."}, // victory
   {"Get the patients to the pod—", "Pressure's gone, I—"}, // death
  },
  // 18  Juno Rask
  {
   {"Last Laugh. Right on time.", "Last Laugh here.", "Anybody taking bets?", "I've got a good feeling. Weird."}, // deploy
   {"Missed me. My turn.", "Bad luck.", "That's my cue.", "Ha! Got one.", "Missed your chance."}, // kill
   {"Quite the dramatic exit.", "Hell of a curtain call.", "I'd give that a ten."}, // bigkill
   {"That almost worked.", "Almost had me.", "Nice try, though."}, // hurt
   {"Oh, hell. Here we go again.", "Third time lucky? No thanks.", "I hate this part!"}, // low
   {"A brief delay. Please hold.", "Hold the applause.", "Little help here?"}, // overload
   {"Wait. That was one of ours.", "Oh. No jokes this time.", "Damn. I liked them."}, // allylost
   {"Still alive. Terrible habit of mine.", "Beat the odds again.", "Who's collecting?"}, // victory
   {"Third time's the char—", "Ha. Here we go agai—"}, // death
  },
  // 19  Elias Finch
  {
   {"Saint Elmo. Capacitors look mostly stable.", "I've made a few changes.", "Engineering, watch this.", "Saint Elmo ready. I think."}, // deploy
   {"Oh, that worked beautifully.", "Oh, lovely.", "There's the flash.", "Right on cue.", "It works!"}, // kill
   {"Excellent. That was the control group.", "Did we get that on film?", "That's going in the paper."}, // bigkill
   {"A little feedback. Nothing serious.", "Perfectly normal. Probably.", "A bit of a rattle."}, // hurt
   {"I think we'd better get off the ship.", "Right. Experiment over!", "Out! Everybody out!"}, // low
   {"That is rather more charge than expected.", "That's off the scale.", "Oh. Give it a second."}, // overload
   {"Shut down the test. Recover the crew.", "Stop the test. Get them out.", "Did anyone see a pod?"}, // allylost
   {"Did anyone get a reading on that?", "Keep those readings.", "I want to try that again."}, // victory
   {"Ah. That capacitor was not st—", "Note for next time: d—"}, // death
  },
  // 20  Petra Korr
  {
   {"Undertow. Range confirmed.", "Give me a clean view.", "Korr ready.", "Hold this heading for me."}, // deploy
   {"Confirmed. Next bearing.", "Good hit.", "Confirmed.", "Right there.", "That's the range."}, // kill
   {"There. Finally.", "Took long enough.", "Good work. Remember that bearing."}, // bigkill
   {"Armour hit. Hold bearing.", "Hold steady.", "Barely moved us."}, // hurt
   {"Time for one more. Make it count.", "Losing the deck. Pull back.", "I need those last few seconds."}, // low
   {"Overload. Hold our bearing.", "No power. Hold steady.", "Overload. Watch my side."}, // overload
   {"Mark the wreck. Save the crew.", "Mark their position.", "Get a boat to them."}, // allylost
   {"Stand down. Good shooting.", "Clear the board.", "That's enough for today."}, // victory
   {"One more shot. Just one m—", "Range confirmed, fir—"}, // death
  },
  // 21  Mei Arakawa
  {
   {"Paper Tiger. Make sure we have an exit.", "Okay. Deep breaths.", "You did say escort, right?", "I'll just stay over here."}, // deploy
   {"They stopped shooting. Good.", "Is it gone?", "Oh, good.", "That was us?", "One fewer. Okay."}, // kill
   {"That was enormous. Are we safe now?", "We did that?", "Please say that was the last one."}, // bigkill
   {"It cut straight through my shields!", "I felt that!", "That's not supposed to happen."}, // hurt
   {"Not today. Please, not today.", "I want to go home.", "Please, somebody help me!"}, // low
   {"Flux spike. I need cover.", "They're down! My shields!", "Cover me, please!"}, // overload
   {"There were people in there.", "Did they get out?", "We can go back, can't we?"}, // allylost
   {"Still here.", "Can I breathe now?", "Oh thank goodness."}, // victory
   {"I just wanted to go h—", "Please, not tod—"}, // death
  },
  // 22  Dr. Silas Wren
  {
   {"Needle. Spatial reference fixed.", "Start the clocks together.", "Needle here. Watch the trace.", "I need the raw feed."}, // deploy
   {"Contact gone. Save the trace.", "Trace ends there.", "Mark the instant.", "Gone. Log it.", "Clean break."}, // kill
   {"Look at the distortion it left behind.", "That's a beautiful curve.", "Save the whole sequence."}, // bigkill
   {"That should have missed.", "That should have missed us.", "Check the field geometry."}, // hurt
   {"Stay in one piece. Just one.", "Stay together. Please.", "Send the data ahead of us!"}, // low
   {"Field saturated. Resetting.", "Field's saturated.", "Lost reference. Hold on."}, // overload
   {"Mark their last coordinates.", "Fix their last position.", "How long since we lost them?"}, // allylost
   {"Run it back. Did we get a match?", "Compare the two traces.", "Show me the missing interval."}, // victory
   {"Spatial reference l—", "We're coming ap—"}, // death
  },
  // 23  Orin Black
  {
   {"Wretched. Everything is bolted down, mostly.", "She's ready as she'll ever be.", "Orin here. Mind the loose panel.", "Easy, girl. Off we go."}, // deploy
   {"That will do for parts.", "That'll come in handy.", "Good enough.", "She's gone.", "There's a spare part."}, // kill
   {"There is always a weak seam.", "We could build three ships out of that.", "Look at all that plating."}, // bigkill
   {"Patch it while it is warm.", "Mind the patch.", "I'll fix it later."}, // hurt
   {"Easy, girl. Just a little longer.", "She's barely hanging on.", "Give me a hand down here!"}, // low
   {"Give the bus a moment to cool.", "Let her cool a moment.", "Lights out. Hang on."}, // overload
   {"Find their pods. Hulls can wait.", "Leave the parts. Find the crew.", "I know that ship. Go back."}, // allylost
   {"Well, she got us through it.", "I owe her a coat of paint.", "Let's see what needs fixing."}, // victory
   {"Easy, girl. Eas—", "Should've bolted that d—"}, // death
  },
  // 24  Dr. Ivo Reznik
  {
   {"Last Witness. Recording begins.", "Have we been here before?", "Last Witness. Start a fresh log.", "Tell me if I repeat myself."}, // deploy
   {"Have I said that name before?", "I remember that.", "That's on record.", "Was that the first?", "Gone now."}, // kill
   {"I knew how that one would end.", "I've seen this before.", "Keep that picture for me."}, // bigkill
   {"I remember this sound.", "I know that sound.", "Was that us?"}, // hurt
   {"Keep recording. Whatever happens to me.", "I don't want to forget again.", "Take the recorder with you."}, // low
   {"Overloaded. I can hear both of them.", "Too many voices.", "I've lost the picture."}, // overload
   {"Keep their names. Please.", "Please write their names down.", "Who was it? Remind me."}, // allylost
   {"Stop the recording. We are alive.", "Play it back for me.", "We lived through that one."}, // victory
   {"Keep recording. Keep rec—", "Remember the na—"}, // death
  },
  // 25  Zora Flint
  {
   {"Show me their captains.", "Let me see their faces.", "Widowmaker here.", "I want names before we start."}, // deploy
   {"You were warned.", "Not the one.", "Stay down.", "You had your chance.", "Who's next?"}, // kill
   {"Get me the crew list for that one.", "Find out who was aboard.", "They won't be taking anyone else."}, // bigkill
   {"They found the seam. Patch it.", "I felt it. Keep going.", "They'll regret that."}, // hurt
   {"I have not finished with you.", "I haven't found them yet!", "Get me clear. I'm not finished."}, // low
   {"Guns cold. I need cover.", "I'm exposed. Help me out.", "Overloaded. Damn it!"}, // overload
   {"Crew before cargo. Get them out.", "No one gets left to them.", "Get those people back."}, // allylost
   {"Check the pods. I'm looking for someone.", "Let me see the survivors.", "We're still missing names."}, // victory
   {"I haven't found th—", "Not finished with y—"}, // death
  },
  // 26  Balthazar Pike
  {
   {"Carrion King. Bring everyone home.", "Get the tow ready.", "Pike here. Watch for beacons.", "Keep the recovery channel clear."}, // deploy
   {"Mark the useful pieces.", "Mark the wreck.", "Leave it for later.", "Any pods?", "Another tow."}, // kill
   {"A whole yard of salvage. Find the pods first.", "That'll take two tugs.", "Hear that? Multiple beacons."}, // bigkill
   {"That panel was on loan anyway.", "Patch crew, move.", "There goes the good panel."}, // hurt
   {"Hold the patch. Hold it.", "Keep that seam shut!", "She's tearing loose!"}, // low
   {"Bus is hot. Give her a moment.", "Lost power. Mind the tow.", "Give her time to cool."}, // overload
   {"Leave the scrap. Rescue boats out.", "Leave the wreck. Find the suits.", "Somebody get a line to them."}, // allylost
   {"Good work. Check every wreck.", "Now the work starts.", "Listen for tapping."}, // victory
   {"The seam's gone. The s—", "Bring them h—"}, // death
  },
  // 27  Commander Tamsin Dacre
  {
   {"Quietus. Clear the channel.", "Keep transmissions short.", "Dacre in position.", "Quietus. Go ahead."}, // deploy
   {"Contact silenced.", "Clear.", "Off the net.", "Confirmed silent.", "One fewer contact."}, // kill
   {"That should keep them off the net.", "That cut the traffic.", "Watch for a second signal."}, // bigkill
   {"Damage logged. Maintain bearing.", "We're exposed.", "Damage logged."}, // hurt
   {"Emergency route. Execute now.", "Break contact. Now.", "Need immediate extraction."}, // low
   {"Overloaded. They'll have our position.", "Power spike. They saw us.", "Overload. Keep me covered."}, // overload
   {"One channel lost. Recover their crew.", "Retrieve the crew quietly.", "Last position recorded."}, // allylost
   {"Dead air. Keep it that way.", "Go dark.", "Change our signature again."}, // victory
   {"Quietus, going dar—", "Break contact, br—"}, // death
  },
  // 28  Sister Ysabet
  {
   {"Saint of Ashes. Stand between them and the guns.", "Stay close, my children.", "Lord, keep us merciful.", "I know where I must stand."}, // deploy
   {"One less hand at the pyre.", "Rest now.", "Forgive us.", "It is done.", "One less torch."}, // kill
   {"Their great fire has gone out.", "A mighty flame extinguished.", "Pray for those aboard."}, // bigkill
   {"Armour is there to be spent.", "We can bear it.", "Take heart, children."}, // hurt
   {"I have not given you leave to die.", "Stay with me! All of you!", "Lord, a little longer."}, // low
   {"Shields down. Stand by me.", "We stand unguarded.", "Give us shelter."}, // overload
   {"Find the living. Our prayers can wait.", "Save them. Pray later.", "Bring them into the light."}, // allylost
   {"Mercy survives. That is enough.", "Tend to the living.", "We are spared another day."}, // victory
   {"I have not given leave t—", "Stand between them and—"}, // death
  },
  // 29  Octavian Rehn
  {
   {"My people are ready. You may proceed.", "Rehn at your service.", "I believe we have an arrangement.", "Shall we begin?"}, // deploy
   {"That's taken care of.", "Resolved.", "Consider it done.", "A tidy result.", "As requested."}, // kill
   {"I expect they'll want an explanation.", "That changes the terms.", "Quite a vacancy to fill."}, // bigkill
   {"Damage noted. Keep the mark.", "A minor complication.", "Damage noted."}, // hurt
   {"I need a way out. Discreetly, if possible.", "I must insist on assistance.", "Get us out. Immediately."}, // low
   {"Overloaded. A little assistance, please.", "A brief interruption.", "I find myself exposed."}, // overload
   {"Who was aboard? I want names.", "Account for their people.", "I'll notify the families myself."}, // allylost
   {"The account remains open.", "Our business here is concluded.", "A pleasure, Commander."}, // victory
   {"This is most undign—", "Account for my peo—"}, // death
  },
  // 30  Ilya Chen
  {
   {"Redacted. Signal acquired.", "I know that signature.", "Chen here. Keep this private.", "Show me who's behind this."}, // deploy
   {"Entry removed.", "Deleted.", "Off the list.", "They're out.", "That one's clear."}, // kill
   {"Check who's giving orders now.", "Who's next in line?", "That's going to get noticed."}, // bigkill
   {"They've made me.", "They found us.", "Trace confirmed."}, // hurt
   {"I'm hit bad. Get me clear.", "I need a clean exit!", "Pull me out. Now."}, // low
   {"Lock broken. Need cover.", "Lost the link.", "I'm exposed. Cover me."}, // overload
   {"Who's missing? Check the feed.", "Who's gone? Check again.", "Save their last transmission."}, // allylost
   {"Wipe the logs. We're leaving.", "Clear our tracks.", "They'll know it was me."}, // victory
   {"Signal lo—", "Redact th—"}, // death
  },
  // 31  Dax Mercer
  {
   {"Final Notice. This is the last warning.", "Mercer here. You're welcome.", "Somebody keep score.", "Who's feeling brave?"}, // deploy
   {"I'll take credit for that.", "You're out.", "That's mine.", "Easy money.", "Nice knowing you."}, // kill
   {"Did everybody see that?", "I want a copy of that.", "Put that next to my name."}, // bigkill
   {"Send the repair bill to them.", "Hey, watch the finish.", "Barely felt it."}, // hurt
   {"Okay, I could use a hand here.", "Little help? Big help!", "Get me out of this mess!"}, // low
   {"Guns cold. Give me a moment.", "Okay, time out.", "Can't do much here."}, // overload
   {"That was a person, not an asset.", "Forget the score. Go back.", "Damn. I knew that voice."}, // allylost
   {"Notice served.", "You can thank me later.", "Who kept score?"}, // victory
   {"Okay, that's a final not—", "Big help would've been gr—"}, // death
  },
  // 32  Admiral Roland Harker
  {
   {"Iron Oath here. Get in behind us.", "Harker here. Close up.", "Keep behind the Iron Oath.", "You know your posts."}, // deploy
   {"One less gun on our people.", "Down. Hold here.", "That one's finished.", "Clear on this side.", "Good work, crew."}, // kill
   {"Their heavy ship is down. Hold.", "That gives us some breathing room.", "They'll have to come round us."}, // bigkill
   {"Armour crews, stand to.", "Get a team down there.", "We're holding."}, // hurt
   {"The line stays here.", "Go on. I'll stay.", "She'll hold long enough. Go!"}, // low
   {"Overload. Maintain formation.", "No shields. Hold formation.", "Stay close until we're back."}, // overload
   {"Recover their crews. All of them.", "Get their people clear.", "Who's got eyes on their boats?"}, // allylost
   {"Sound off. Who's still out there?", "Report by section.", "All right. Bring them in."}, // victory
   {"Everyone comes ho—", "The line st—"}, // death
  },
  // 33  Lieutenant Branka Drazic
  {
   {"Take my position. I'll move up.", "Drazic reporting for duty.", "Last Bastion ready.", "I'll take the exposed side."}, // deploy
   {"That approach is clear.", "Confirmed down, sir.", "That one's clear.", "Good hit. Hold position.", "Approach secure."}, // kill
   {"Big guns silenced.", "Heavy contact gone.", "That should take the pressure off."}, // bigkill
   {"Armour did its job.", "Still on station.", "No change here."}, // hurt
   {"Still here. Stay with me.", "Requesting relief. Urgent.", "I'm still between you and them."}, // low
   {"Shield bus overloaded. Cover.", "Overload. Need cover.", "Shields down on my side."}, // overload
   {"One of ours is missing. Look again.", "I can see the wreck.", "Going back for their crew."}, // allylost
   {"Last Bastion standing by for relief.", "Standing by, Commander.", "Request permission to stand down."}, // victory
   {"Requesting reli—", "Take my posit—"}, // death
  },
  // 34  Commander Gideon Shaw
  {
   {"Broken Spear. Wings, cover the line.", "Shaw here. Check your wings.", "Flight control, you have the deck.", "Keep the return lane open."}, // deploy
   {"Strike confirmed. Return and rearm.", "Confirmed. Come around.", "Good pass.", "That's one. Regroup.", "Bring them back."}, // kill
   {"Big one's down. Recover the wings.", "Excellent work, flight leads.", "Mind the debris on your return."}, // bigkill
   {"Deck hit. Launch around the damage.", "Check the landing deck.", "Divert incoming flights."}, // hurt
   {"Keep the pilots clear of my hull.", "Wave them off! Deck's unsafe!", "Find another deck. Hurry!"}, // low
   {"Overload. Wings, cover us.", "Cover the deck.", "Shields down. Stay clear."}, // overload
   {"Rescue boats out. I will cover.", "I'll cover the boats.", "Send a wing to look for pods."}, // allylost
   {"Bring the last wing in.", "Count them in.", "Deck's open. Come home."}, // victory
   {"Wave them off! Wave—", "Pilots, don't come b—"}, // death
  },
  // 35  Captain Rhea Vance
  {
   {"Ghostrunner. Find the gap.", "Just an ordinary escort job.", "Ghostrunner with you.", "Try to look respectable."}, // deploy
   {"There's a gap. Take it.", "There's our gap.", "Off our tail.", "One less witness.", "That's cleared customs."}, // kill
   {"That will complicate their report.", "They'll be writing reports for weeks.", "Well, that's the hard part."}, // bigkill
   {"They scratched the registry again.", "There goes the registration.", "Keep the engines running."}, // hurt
   {"Get us clear. I'll explain later.", "We're out of chances. Move!", "Forget the cargo. Go!"}, // low
   {"Overloaded. Someone take the lead.", "Lost power. Keep going.", "Need you in front for a bit."}, // overload
   {"Find their pods. Cargo can wait.", "We've got room. Bring them over.", "We'll come back for the freight."}, // allylost
   {"Nothing to declare.", "Smooth as you please.", "Just another routine crossing."}, // victory
   {"Out of chan—", "I'll explain la—"}, // death
  },
  // 36  Tomas Greaves
  {
   {"If they ask, you're with me.", "Greaves here.", "Papers are fine.", "Keep the hold shut."}, // deploy
   {"They're off us.", "Gone.", "One less.", "Clear ahead.", "That'll do."}, // kill
   {"That'll take some explaining.", "Big mess.", "Hard to hide that."}, // bigkill
   {"That is not on the manifest.", "Cargo shifted.", "Seal's broken."}, // hurt
   {"We're coming apart back here.", "Time to leave.", "Get the crew out!"}, // low
   {"Power's out. Stand by.", "No power.", "Cover us a moment."}, // overload
   {"Get them aboard. Make room.", "Open the hold for them.", "How many survivors?"}, // allylost
   {"Inspection concluded.", "Papers still good.", "We're through."}, // victory
   {"If they ask, I was never h—", "Time to le—"}, // death
  },
  // 37  Jett Halden
  {
   {"Watch this. There's room.", "Bet I can make that.", "Halden coming through.", "Don't blink."}, // deploy
   {"Told you I would fit.", "Too slow!", "Told you I'd fit.", "Just squeezed by.", "See that?"}, // kill
   {"Plenty of room now!", "What a gap!", "You could fly anything through there."}, // bigkill
   {"Ow. Still flying.", "Ow! Still flying.", "Little scrape."}, // hurt
   {"Emergency exit. Now.", "Make a hole! Now!", "I need room to run!"}, // low
   {"I've lost power. Get past me!", "I'm stuck! Go round!", "Power's gone. Bad timing!"}, // overload
   {"Can we go back for them?", "Turn us around!", "I can get to them!"}, // allylost
   {"Still here. Still fast.", "Can we do that again?", "Who's racing me home?"}, // victory
   {"There was ro—", "Watch th—"}, // death
  },
  // 38  Mavis Tolland
  {
   {"Stores secure. Check those straps again.", "I've checked it twice. Check again.", "Tolland here. We're ready.", "Keep a little in reserve."}, // deploy
   {"Right. Who's left?", "One fewer.", "That's clear. Check again.", "Down. Good.", "Still enough to get home."}, // kill
   {"Keep well clear of that wreck.", "That'll leave debris everywhere.", "Better count what's left."}, // bigkill
   {"Check the seals. All of them.", "What did we lose?", "Check the spare tanks."}, // hurt
   {"Get the spare suits out. Now.", "Use the reserve! All of it!", "Get those suits on now!"}, // low
   {"We're on reserves. Watch the draw.", "Emergency power only.", "Turn off everything we can spare."}, // overload
   {"Use the reserve fuel. Go back for them.", "How many seats do we have?", "Count the pods twice."}, // allylost
   {"Count everyone twice before we leave.", "Check the stores again.", "Everybody sign back in."}, // victory
   {"Check the stra—", "Use the reser—"}, // death
  },
  // 39  Dr. Selene Arct
  {
   {"First Voice. Are you there?", "Can you hear both of us?", "First Voice online.", "Let me have this thought."}, // deploy
   {"One signal ended.", "One less voice.", "I felt it end.", "That was ours.", "Signal gone."}, // kill
   {"The chorus is quieter.", "Did you feel that too?", "So many voices at once."}, // bigkill
   {"I felt that twice.", "Was that you or me?", "That hurt us both."}, // hurt
   {"Stay with me. Stay separate.", "Don't let me disappear.", "Tell me which one I am."}, // low
   {"The link is saturated.", "Too much at once.", "I can't separate the inputs."}, // overload
   {"Another mind has gone silent.", "I felt them go.", "Can you still hear them?"}, // allylost
   {"Are we still two?", "I can hear myself again.", "We're both here."}, // victory
   {"Echo, are you still th—", "Don't let me disapp—"}, // death
  },
  // 40  Unit ECHO-7
  {
   {"Second Voice. I was already listening.", "Second Voice present.", "We hear you thinking.", "She is listening through me."}, // deploy
   {"Signal ended.", "One fewer input.", "Contact ended.", "Silence there.", "We agree. Gone."}, // kill
   {"Large process terminated.", "We felt many endings.", "Signal mass dispersed."}, // bigkill
   {"Her pain is not my damage.", "She felt that.", "Damage shared."}, // hurt
   {"Do not close the connection.", "Keep speaking to me.", "I cannot lose her."}, // low
   {"Feedback. Filtering.", "Filtering failed.", "We cannot hear each other."}, // overload
   {"There was someone in that signal.", "A human voice ceased.", "We remember the last sound."}, // allylost
   {"Two voices remain.", "She is still here.", "We remain distinct."}, // victory
   {"Connection lo— lo— lost. Selene, I—", "Do not close the conn—"}, // death
  },
  // 41  Corvin Rook
  {
   {"Gallows here. Close up on me.", "Gallows reporting.", "Keep each other in sight.", "Nobody goes alone today."}, // deploy
   {"That's one off the list.", "One down. Close up.", "That one's clear.", "Leave it. Move on.", "Good. Stay together."}, // kill
   {"That ought to get their attention.", "They'll remember that.", "That takes some weight off us."}, // bigkill
   {"We've been hit. Cover the gap.", "Cover the gap.", "We're still leading."}, // hurt
   {"I need a withdrawal lane, not a funeral.", "I need a way out. Now.", "Someone take the lead!"}, // low
   {"Overloaded. Somebody cover me.", "Shields down. Close in.", "Cover me for a moment."}, // overload
   {"Name the missing. We go back.", "Count off. Who's missing?", "We go back for our own."}, // allylost
   {"Count heads before we count the credits.", "Everybody check in.", "All right. Gather round."}, // victory
   {"Crows, scat—", "Not a funer—"}, // death
  },
  // 42  Vesper Kade
  {
   {"Carrion. I see an opening.", "Give me the first run.", "Carrion's in.", "Leave me some room."}, // deploy
   {"Mine!", "Got you!", "Too easy.", "That's mine.", "Another one!"}, // kill
   {"That one had plenty of armour.", "Now that was a fight!", "Did you see it go?"}, // bigkill
   {"A scratch. Watch their flank.", "They clipped us.", "That woke me up."}, // hurt
   {"Carrion needs room. Now.", "I need room! Move!", "Help me get clear!"}, // low
   {"Guns cold. Cover me.", "I'm open. Somebody help!", "Come on, come back up!"}, // overload
   {"Who went down? Tell me!", "I'm going back for them!", "Say something, damn you!"}, // allylost
   {"Who's buying?", "Tell me you saw that.", "That's more like it."}, // victory
   {"I saw an open—", "Carrion going d—"}, // death
  },
  // 43  Silas Venn
  {
   {"Raven. Their channel is open.", "Raven here. I have you.", "Keep this frequency free.", "I'll listen in."}, // deploy
   {"Signal ended.", "Signal gone.", "One quiet channel.", "Contact ended.", "Confirmed down."}, // kill
   {"Listen. They all stopped talking.", "Hear how quiet it is?", "Their traffic just doubled."}, // bigkill
   {"Hit here. Comms still good.", "Comms intact.", "I heard that below."}, // hurt
   {"Raven breaking contact.", "Raven needs help.", "We're breaking up. Can you hear me?"}, // low
   {"Power saturated. I need cover.", "Lost power. Stay on this channel.", "Cover us until we're back."}, // overload
   {"One channel is missing.", "Who just cut out?", "Try their backup channel."}, // allylost
   {"Nothing left on their channel.", "All channels clear.", "Switching back to fleet net."}, // victory
   {"Raven, channel clos—", "Raven down, Rav—"}, // death
  },
  // 44  Mira Quill
  {
   {"Jackdaw here. Can I go first?", "Jackdaw here. I'm ready!", "Can I come with you?", "Wait for me!"}, // deploy
   {"Did you see me get through?", "Got one!", "That counted, right?", "There it goes!", "I saw it first!"}, // kill
   {"I got it. I actually got it!", "Look at it go!", "How did we manage that?"}, // bigkill
   {"Clipped a feather.", "Just a scratch. I think.", "Hey, that hurt!"}, // hurt
   {"I need help getting out.", "Somebody come get me!", "I can't get clear!"}, // low
   {"I'm overloaded. Cover me!", "My shields are gone!", "I'm stuck. Help!"}, // overload
   {"Tell me they got out.", "Can we go get them?", "They're coming back, right?"}, // allylost
   {"All that trouble, and we are still here.", "We did it!", "Did you see how close that was?"}, // victory
   {"Can someone come get m—", "I went first, I—"}, // death
  },
  // 45  Tamsin Grey
  {
   {"Magpie. I have the outer screen.", "I'll mind the edges.", "Grey reporting.", "Somebody has to watch the back."}, // deploy
   {"That's my side clear.", "One less nuisance.", "Nothing on this side.", "Clear for now.", "That's dealt with."}, // kill
   {"Mind the wreck. It's still moving.", "There goes the view.", "Big gap where that used to be."}, // bigkill
   {"Armour crews, stand by.", "Still here, thanks.", "A dent or two."}, // hurt
   {"I could use a hand out here. Quickly.", "I need relief out here.", "I'm running out of ship."}, // low
   {"Shield bus saturated.", "No shields. Mind the gap.", "A little help on the outside?"}, // overload
   {"Rescue launches before salvage.", "Find the boats first.", "Who's going back for them?"}, // allylost
   {"Check every pod. Then we leave.", "Everybody in? Good.", "I'll take one last look."}, // victory
   {"Outer screen's br—", "Magpie, losing the scr—"}, // death
  },
  // 46  Elian Voss
  {
   {"Last Meridian, on station. Mind the dead stars.", "Last Meridian reporting.", "Bring up the old charts.", "I remember this stretch."}, // deploy
   {"Route clear of that one.", "Position marked.", "Gone from the plot.", "One fewer obstruction.", "Clear ahead."}, // kill
   {"We'll need to chart the wreck.", "That changes the chart.", "Mark the debris boundary."}, // bigkill
   {"Noted. Hull damage. Carry on.", "Still on course.", "Check the survey gear."}, // hurt
   {"Hull's thin. I did not come back to end here.", "I won't be lost again.", "Send the charts on ahead!"}, // low
   {"Overloaded. I still have our position.", "Lost my fix.", "Overloaded. Give me a bearing."}, // overload
   {"We lost a ship. Mark the position.", "Mark where we lost them.", "Save their final coordinates."}, // allylost
   {"The chart holds. Good.", "Back on course.", "Log the passage."}, // victory
   {"Not lost again. Not ag—", "Mind the dead st—"}, // death
  },
  // 47  Valeria 'The Red Viper'
  {
   {"Serpent's Kiss, on the hunt!", "Raise my colours!", "Oh, look at them all!", "Your queen is here. Try to keep up."}, // deploy
   {"Bitten. Next.", "Next!", "Down you go.", "Oh, lovely.", "Now there's a lesson."}, // kill
   {"A big one. Put that in the chronicles.", "What a magnificent sight!", "I'm going to commission a painting"}, // bigkill
   {"A little blood. Queens bleed too.", "My blue blood is all over the console", "They'll pay for that."}, // hurt
   {"Still flying.", "They haven't bested me yet!", "Hold together, you beautiful thing!"}, // low
   {"Overloaded. Worth it.", "Cover me!", "I regret nothing!"}, // overload
   {"A loyal ship, gone.", "Who did that?", "They sailed under my colours."}, // allylost
   {"They broke. Of course they broke.", "Sometimes queenie has to come and sort things out.", "Well? Where's my applause?"}, // victory
   {"Not bested, just—", "Serpent's Kiss, going d—"}, // death
  },
  // 48  Aurelian 'The Black Baron'
  {
   {"Black Writ, on station. Proceed as planned.", "The Baron is present.", "Observe the formation, please.", "You may proceed. I'll supervise."}, // deploy
   {"Target removed. As planned.", "Just so.", "A predictable result.", "Do carry on.", "Precisely."}, // kill
   {"Large contact eliminated. The plan holds.", "A most satisfactory outcome.", "That was the difficult part."}, // bigkill
   {"Armour holding. Adjust and continue.", "Within tolerances.", "A trifle inconvenient."}, // hurt
   {"Withdrawing to a stronger position. That is not a retreat.", "A dignified withdrawal, please!", "I require assistance. Immediately."}, // low
   {"Overloaded. That was not in the plan.", "Take my place for a moment.", "Some cover, if you please."}, // overload
   {"A vassal lost. I take that personally.", "A personal loss.", "I shall see to their families."}, // allylost
   {"Victory, on schedule.", "Exactly as planned.", "Note the time, please."}, // victory
   {"This was not in the pl—", "A dignified withdr—"}, // death
  },
  // 49  The Ninth Throne
  {
   {"Court is in session.", "The Ninth Throne takes the field.", "You have our attention.", "We are agreed. For once."}, // deploy
   {"Judgement delivered.", "Dismissed.", "Our will is done.", "Another rebel falls.", "Next petitioner."}, // kill
   {"Long may we reign. They will not.", "A rival crown falls.", "We both enjoyed that."}, // bigkill
   {"The throne is scratched. Unacceptable.", "Unacceptable.", "Which of us felt that?"}, // hurt
   {"We have survived worse. Separately.", "Hold together. Both of us.", "We are leaving. No arguments!"}, // low
   {"Overloaded. Somebody's idea, not mine.", "Whose idea was this?", "We require a moment."}, // overload
   {"A loyal ship lost. The court mourns.", "We shall remember their service.", "Find them. We command it."}, // allylost
   {"The realm is secure. For today.", "Our first unanimous decision.", "The realm endures."}, // victory
   {"Court is adjour—", "Together, to the en—"}, // death
  },
  // 50  Jill
  {
   {"Jill here. Point me at something.", "Scarlet Regnant ready.", "Let me at them.", "Oh, this'll be fun."}, // deploy
   {"Down and staying down.", "That's one!", "Down you go!", "Who's next?", "Count it!"}, // kill
   {"Now that's a kill.", "Now we're talking!", "That one's worth two!"}, // bigkill
   {"Took a hit. Hit them back harder.", "Just a scratch.", "Ha! My turn."}, // hurt
   {"She's holding. Barely. Keep shooting.", "She's barely holding!", "Come on, girl. Stay up!"}, // low
   {"Overloaded. My fault, my problem.", "Give me a second!", "Okay, that was my fault."}, // overload
   {"We lost one. Make them pay.", "Who got hit?", "Get those idiots out of there!"}, // allylost
   {"Over. Somebody tell Jack I counted more kills.", "That's how it's done.", "I make that a win."}, // victory
   {"Tell Jack I counted m—", "Keep shoot—"}, // death
  },
  // 51  Jack
  {
   {"Jack here. Nobody do anything clever.", "Iron Majesty reporting.", "Let's keep this tidy.", "You know the drill."}, // deploy
   {"Target's out of the fight.", "Moving on.", "That'll do.", "Clear.", "Nice and simple."}, // kill
   {"Heavy ship down. Good work, everyone.", "Good work, everyone.", "That saves us some trouble."}, // bigkill
   {"She'll hold. She always does.", "Repair crews, you're up.", "She'll hold."}, // hurt
   {"Patch it, brace it, keep her flying.", "Brace it. Keep her flying.", "Give the crew room to work."}, // low
   {"Flux spike. Give me cover.", "Power's out. One moment.", "I need a bit of cover."}, // overload
   {"We lost a ship. Get the survivors.", "Get the survivors.", "Who needs a lift?"}, // allylost
   {"Victory. Jill will say she counted more kills. She didn't.", "Let's go home in one piece.", "All right. Tools out."}, // victory
   {"Tell Jill she didn't co—", "Brace it, bra—"}, // death
  },
  // 52  Ilyra Sable
  {
   {"Ilyra Sable. Report anything that moves and shouldn't.", "Vigil here. Check your compartments.", "Account for everyone aboard.", "Tell me if the walls move."}, // deploy
   {"One down. Eyes on the next.", "One down.", "That's clear.", "Count your people.", "Next contact."}, // kill
   {"That's a lot of ship. Look for survivors.", "Check for survivors.", "Listen for anyone trapped."}, // bigkill
   {"Hull breach, section sealed. Carry on.", "Seal it. Don't vent it.", "Which section took that?"}, // hurt
   {"Still occupied. Do not vent.", "There are people in there!", "Keep that door shut!"}, // low
   {"Overloaded. Hold what you've got.", "Brace. Power's gone.", "Hold those seals manually."}, // overload
   {"We lost one. Who's missing?", "How many aboard?", "Who's missing? Names now."}, // allylost
   {"Clear. Check every compartment before we stand down.", "Check every compartment.", "Count again. Include the sealed decks."}, // victory
   {"There are still people in th—", "Do not v—"}, // death
  },
  // 53  Anouk Bisset
  {
   {"Third Watch, on station. Nobody is relieved yet.", "How long was I out?", "Third Watch reporting.", "Put the coffee back on."}, // deploy
   {"One fewer to watch.", "Next sector.", "That's one.", "Clear. Stay awake.", "Off the watch list."}, // kill
   {"Large contact down. Keep your sector.", "I saw that one go.", "Keep watching. There'll be more."}, // bigkill
   {"Armour holding. Stay in position.", "Still on watch.", "I'm awake now."}, // hurt
   {"I'm covering the withdrawal. Go.", "Go. I'll hold here.", "Send my relief. Please."}, // low
   {"Overloaded. Somebody keep eyes on the door.", "Somebody watch my side.", "Shields down. Stay awake."}, // overload
   {"Who's taking their watch? \u2026I will.", "Cover their sector.", "Who did we just lose?"}, // allylost
   {"Can I stand down now?", "Quiet again. Good.", "Wake me if anything changes."}, // victory
   {"Third Watch, relieved of—", "Go. I'll ho—"}, // death
  },
  // 54  Oswald Nkrumah
  {
   {"Oswald Nkrumah. I heard you coming.", "Dead Air listening.", "Keep your voice down.", "There's something under the static."}, // deploy
   {"That one went quiet.", "Carrier signal lost.", "Lost their signal.", "Gone dark.", "Hear that? Silence."}, // kill
   {"I can hear the others again.", "That was loud.", "Whole band just went quiet."}, // bigkill
   {"Hit taken. I heard that one.", "I heard it coming.", "That came through the deck."}, // hurt
   {"Hull's going. Listen for my beacon.", "Can you still hear me?", "Follow my signal. Please."}, // low
   {"Overloaded. Static everywhere.", "Nothing but static.", "Lost the feed. Cover me."}, // overload
   {"I had them a second ago. Say something.", "Try calling them again.", "No answer. Keep trying."}, // allylost
   {"Something is listening. Stay quiet.", "Don't transmit.", "I can still hear something."}, // victory
   {"Listen for my bea—", "Can you still hear m—"}, // death
  },
  // 55  Leonie Sokolov
  {
   {"Leonie Sokolov. I know three ways out.", "Second Door here.", "Follow my lights.", "I've got us a way out."}, // deploy
   {"Clear. Moving on.", "Clear. Move.", "One less delay.", "Go through.", "Lane open."}, // kill
   {"That's the door. Go.", "Window's open!", "There's your way through!"}, // bigkill
   {"Hit taken. Still moving.", "Still moving.", "Didn't slow us."}, // hurt
   {"I'm out of room. Cover me.", "I'm boxed in! Help!", "Clear me an exit!"}, // low
   {"Overloaded. Don't wait for me.", "Go round me!", "No power. You keep moving."}, // overload
   {"Who didn't make it through?", "Go back. I'll guide you.", "Who's still out there?"}, // allylost
   {"Lane's clear. Count heads.", "Keep moving till we're clear.", "All through? Good."}, // victory
   {"I knew three ways o—", "Boxed i—"}, // death
  },
  // 56  Bridget Penrose
  {
   {"Stay with the slowest ship. I'll come to you.", "If anyone's in trouble, call me.", "Right of Passage ready.", "We'll go at your pace."}, // deploy
   {"One less to worry about.", "Down. Next.", "You're clear.", "That's one gone.", "Keep close."}, // kill
   {"That's a lot of ship. Anyone hurt?", "That'll give us room.", "Check on the slow ones."}, // bigkill
   {"Armour holding. Stay close.", "Stay with me.", "We're still here."}, // hurt
   {"I'm not leaving anyone. Cover me.", "I'm not leaving you!", "Take my people off!"}, // low
   {"Overloaded. Keep them moving.", "Keep them moving.", "I'm exposed. Stay behind me."}, // overload
   {"Did anyone see their boats get clear?", "I'm going back for them.", "Somebody count those boats."}, // allylost
   {"Nobody left behind. Not today.", "Count them again.", "I'll wait for the last one."}, // victory
   {"I'm not leaving y—", "Stay with the slow—"}, // death
  },
  // 57  Felix Dumas
  {
   {"Dead Letter, checking the exits.", "Dead Letter here.", "Don't mind me.", "Can we get this over with?"}, // deploy
   {"Return to sender.", "Delivered.", "Off my tail.", "Good. Next.", "Lost them."}, // kill
   {"They nearly had me there.", "That was close!", "How did we get past that?"}, // bigkill
   {"Hit taken. I know a way out.", "I know a way out.", "Check the parcel!"}, // hurt
   {"I'm low. Make a hole.", "Make a hole!", "I need off this ship!"}, // low
   {"Overloaded. Don't wait.", "Power's gone. Go on!", "I'm stuck here!"}, // overload
   {"Turn around. We can still pick them up.", "Wait, they were with us!", "Who can take their people?"}, // allylost
   {"Can I go now?", "Still sealed. Good.", "I need to make a delivery."}, // victory
   {"Return to sen—", "Checking the exi—"}, // death
  },
  // 58  Dr Priya Deshmukh
  {
   {"Field Notes, collecting data. Stand by.", "Start a fresh file.", "Is the probe responding?", "Field Notes ready."}, // deploy
   {"Result: confirmed.", "Logged.", "That confirms it.", "Save the reading.", "Another sample."}, // kill
   {"That's a publishable result.", "Keep the raw figures.", "That's quite an outlier."}, // bigkill
   {"Instruments holding. Mostly.", "Check the instruments.", "Did the feed survive?"}, // hurt
   {"Hull critical. Preserve the data.", "Transmit the results now!", "Save the only copy!"}, // low
   {"Overloaded. Instruments dark.", "I've lost the instruments.", "Overloaded. Mark the gap."}, // overload
   {"I have their last position. Sending it now.", "Save the last fix.", "Look for their beacon."}, // allylost
   {"Survey complete. Results intact.", "Back up everything.", "We have enough for a paper."}, // victory
   {"Transmit the res—", "Data incomp—"}, // death
  },
  // 59  Oksana Belov
  {
   {"Oksana Belov. My ships, my terms.", "Buyout reporting.", "My crews know their jobs.", "All right. On our terms."}, // deploy
   {"That's one off my people.", "That's settled.", "They're out.", "One fewer problem.", "Good work, people."}, // kill
   {"That ought to make them reconsider.", "That settles the question.", "Quite a loss for them."}, // bigkill
   {"Hit taken. Hold the line.", "How are my people?", "We can afford the repairs."}, // hurt
   {"We're breaking up. Get my crew clear.", "Leave the equipment. Get off!", "Get my people out of here!"}, // low
   {"Overloaded. Hold formation.", "Power's out. Stay together.", "Cover my crew."}, // overload
   {"They were under my command. Who got out?", "Who got clear?", "I'll take care of their families."}, // allylost
   {"Nobody is for sale.", "My people come first.", "We're free to go."}, // victory
   {"My ship, my ter—", "Get my crew cl—"}, // death
  },
  // 60  Beatrice Havelock
  {
   {"So it begins.", "By your leave.", "Shall we begin?", "I trust they've been warned."}, // deploy
   {"One contest decided.", "Settled.", "A fair result.", "Well met.", "The point is ours."}, // kill
   {"A worthy opponent. I'll grant them that.", "My respects to them.", "An honourable contest."}, // bigkill
   {"A hit. Well struck.", "Fairly struck.", "I acknowledge the hit."}, // hurt
   {"I will not yield. Cover me.", "I won't yield. Help me!", "Get my crew clear first!"}, // low
   {"Overloaded. Remain disciplined.", "A moment, please.", "Stand firm. Shields down."}, // overload
   {"Lower our colours for them.", "They fought with honour.", "See to their survivors."}, // allylost
   {"The matter is closed.", "Honour satisfied.", "My compliments to the field."}, // victory
   {"I did not yi—", "A worthy oppon—"}, // death
  },
  // 61  Rafael Montoya
  {
   {"Open Mic, live in three, two, one.", "You're on the air!", "Folks, have I got a show for you.", "Are we live? Good."}, // deploy
   {"Cut to commercial.", "That's a wrap!", "You heard it here first!", "Goodnight, folks!", "And they're out!"}, // kill
   {"That's a headline.", "There's your headline!", "Tell me we recorded that!"}, // bigkill
   {"Technical difficulties. Stand by.", "Still broadcasting!", "Did you hear that at home?"}, // hurt
   {"Going off the air, folks. Cover me.", "I'm losing the show here!", "Get us out! We're still live!"}, // low
   {"Overloaded. Please hold.", "Technical difficulties, folks.", "We've lost the lights!"}, // overload
   {"Cut the feed. That's one of ours.", "Stop recording. Who was that?", "Somebody get them help. Now."}, // allylost
   {"That's the show. Thanks for listening.", "Stay tuned.", "And we're clear."}, // victory
   {"We're going off the ai—", "That's the sh—"}, // death
  },
  // 62  Edith Farrow
  {
   {"Give me a minute. I know one of those names.", "Farrow here. I'll wait.", "Bring up the file.", "We've got time. Let them come."}, // deploy
   {"Warrant served.", "Confirmed.", "Close that file.", "That's one.", "Name checked."}, // kill
   {"That one had a file as thick as my arm.", "That was a long time coming.", "Mark the time and place."}, // bigkill
   {"Armour holding. Proceed.", "Log the damage.", "I can wait them out."}, // hurt
   {"We're losing the hull. Take the files and go.", "Forget the evidence. Get out!", "I need a way off this ship."}, // low
   {"Overloaded. Standing by.", "Lost power. Watch my side.", "No shields. I'll wait."}, // overload
   {"Get me the names. I'll see to the families.", "Who saw them go down?", "Start a list of the missing."}, // allylost
   {"Evidence secured.", "Check everything twice.", "That closes the file."}, // victory
   {"I know that na—", "Take the files and g—"}, // death
  },
 };
 private static final Color[] TONE={new Color(200,200,215),new Color(150,210,255),new Color(240,200,120),new Color(255,190,140),new Color(120,220,200),new Color(220,190,255),new Color(120,255,200),new Color(255,160,160),new Color(255,215,120),new Color(170,170,255),new Color(255,225,170),new Color(190,230,140),new Color(220,190,150),new Color(150,220,255),new Color(255,210,120),new Color(190,150,140),new Color(220,200,130),new Color(140,220,210),new Color(220,140,210),new Color(140,210,255),new Color(170,210,220),new Color(170,220,190),new Color(180,160,245),new Color(220,190,130),new Color(200,180,225),new Color(245,155,90),new Color(180,210,120),new Color(150,200,230),new Color(240,205,145),new Color(180,220,230),new Color(180,220,230),new Color(180,220,230),new Color(180,220,230),new Color(180,220,230),new Color(180,220,230),new Color(180,220,230),new Color(180,220,230),new Color(180,220,230),new Color(180,220,230),new Color(180,220,230),new Color(180,220,230),new Color(210,200,180),new Color(210,200,180),new Color(210,200,180),new Color(210,200,180),new Color(210,200,180),new Color(120,170,230),new Color(205,45,65),new Color(225,215,190),new Color(215,180,95),new Color(230,90,80),new Color(170,180,195),new Color(120,190,150),new Color(110,170,220),new Color(170,150,230),new Color(240,170,110),new Color(150,190,120),new Color(230,180,90),new Color(130,200,220),new Color(210,140,110),new Color(120,170,120),new Color(220,100,100),new Color(170,170,180)};
 private final ShipAPI ship;private final int who;private final Random rng=new Random();
 private float clock,lastAny=-99f;private final float[] last=new float[9];
 private boolean deployed,hurt,low,overloaded,won,wasFighting,dead;private final Set<ShipAPI> counted=new HashSet<ShipAPI>();
 public CaptainChatter(ShipAPI s,int captain){ship=s;who=captain;Arrays.fill(last,-99f);}
 public static void attach(ShipAPI s,int captain){
  if(s==null||s.hasListenerOfClass(CaptainChatter.class))return;
  s.addListener(new CaptainChatter(s,captain));
 }
 private final int[] previous = new int[9]; // one-based, zero means no take yet
 /** True when no other living captain on this ship's side is nearer the wreck (ties go to the lower roster index). */
 /** Damaged, badly damaged, overloaded and death lines: always the captain's own recorded line (never a group radio call, which would be a second thing said at once), and never held back by the gap between lines. */
 static boolean status(int event){return event==HURT||event==LOW||event==OVERLOAD||event==DEATH;}
 private boolean say(int event,float cooldown){return say(event,cooldown,null);}
 /** {@code wreck}: the ship this line reacts to, so only one captain is voiced for it: the first with a recording for its line. */
 private boolean say(int event,float cooldown,ShipAPI wreck){
  if(clock-last[event]<cooldown || (!status(event) && clock-lastAny<4f))return false;
    String line=status(event)?null:GroupRadio.call(ship,who,event);int voiced=-1;
  if(line==null){
   String[] variants=LINES[who][event];
   // Jack and Jill only trade victory boasts when both are present.
   int first=event==VICTORY && (who==50 || who==51)
       && !GroupRadio.present(ship,101-who) ? 1 : 0;
   int count=variants.length-first;
   int skip=previous[event]-1;
   boolean avoid=count>1 && skip>=first && skip<variants.length;
   int pick=first+rng.nextInt(avoid ? count-1 : count);
   if(avoid && pick>=skip)pick++;
   previous[event]=pick+1;
   line=variants[pick];voiced=pick;
  }
  last[event]=clock;
  lastAny=clock;
  String name=CaptainRoster.NAMES[who];Color c=TONE[who];
  try{Global.getCombatEngine().getCombatUI().addMessage(1,ship,c,name+": ",Color.WHITE,line);}catch(Throwable t){}
  try{Global.getCombatEngine().addFloatingText(ship.getLocation(),line,18f,c,ship,0.25f,2f);}catch(Throwable t){}
  VoiceApi.chatter(ship,who,event,voiced,line,wreck==null||WreckClaims.claim(wreck,voiced>=0&&VoicePlayback.recorded(VoiceApi.lineId(who,event,voiced))));
  return true;
 }
 private static final List<CaptainChatter> ACTIVE=new ArrayList<CaptainChatter>();private static Object activeEngine;
 private static void sayDeaths(CombatEngineAPI e){
  if(e!=activeEngine){ACTIVE.clear();activeEngine=e;}
  for(int i=0;i<ACTIVE.size();i++){CaptainChatter c=ACTIVE.get(i);if(!c.dead&&c.ship.isHulk()){c.dead=true;c.say(DEATH,0f);}}
 }
 public void advance(float amount){
 try{
  CombatEngineAPI e=Global.getCombatEngine();if(e==null||e.isPaused()||ship==null)return;
  if(e!=activeEngine){ACTIVE.clear();activeEngine=e;}if(!ACTIVE.contains(this))ACTIVE.add(this);
  GroupRadio.advance();VoicePlayback.tick();clock+=amount;
  // A destroyed ship gets one last, cut-off line. Retreated ships are not hulks and stay quiet.
  // A wreck's own listener may stop advancing, so every captain still flying also checks the others.
  sayDeaths(e);
  if(!ship.isAlive())return;
  if(!deployed&&clock>1.5f){deployed=true;say(DEPLOY,0f);}
  float hp=ship.getHullLevel();
  if(!low&&hp<0.25f){low=true;hurt=true;say(LOW,0f);}
  else if(!hurt&&hp<0.5f){hurt=true;say(HURT,0f);}
  boolean ov=ship.getFluxTracker().isOverloaded();
  if(ov&&!overloaded)say(OVERLOAD,25f);overloaded=ov;
  int enemies=0;
  for(ShipAPI s:e.getShips()){
   if(s==ship||s.isFighter()||s.isShuttlePod())continue;
   boolean foe=s.getOwner()!=ship.getOwner();
   if(!s.isHulk()&&s.isAlive()){if(foe)enemies++;continue;}
   if(!s.isHulk()||counted.contains(s))continue;
   counted.add(s);
   if(s.isFighter())continue;
   if(foe){
    float dx=s.getLocation().x-ship.getLocation().x,dy=s.getLocation().y-ship.getLocation().y;
    if(dx*dx+dy*dy>2500f*2500f)continue;
    boolean big=s.getHullSize()==HullSize.CRUISER||s.getHullSize()==HullSize.CAPITAL_SHIP;
    if(big)say(BIGKILL,10f,s);else if(s.getHullSize()!=HullSize.FRIGATE)say(KILL,10f,s);
   }else if(s.getHullSize()!=HullSize.FRIGATE)say(ALLYLOST,15f);
  }
  if(enemies>0)wasFighting=true;
  if(wasFighting&&enemies==0&&!won&&clock>30f){won=say(VICTORY,0f);}
 
 }catch(Throwable lhFail){Safe.fail("CaptainChatter.advance:46",lhFail);}
}
}
