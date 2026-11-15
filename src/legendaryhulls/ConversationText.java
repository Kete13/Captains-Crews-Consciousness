package legendaryhulls;
/** Authored scenes. Each line starts with its stable captain index, followed by a vertical bar. */
public final class ConversationText {
 public static final int[][] CAST={{2,29},{39,40},{32,33,34}};
 public static final String[] ARC={"The Open Account","Room for Two","The Order to Stay"};
 public static final String[][] TITLES={{"Names, not numbers","A refusal is a beginning","What remains owed"},{"A knock at the door","Pain across the link","The space between us"},{"The missing channel","Who gave the order?","Permission to disagree"}};
 public static final String[][][] SCENES={
  {
   {"2|You sent me a list. Names of the men who signed the order.","29|And the crews who carried it out. The archive distinguishes between the two.","2|Your corporation was very good at distinctions. Contractor. Dependant. Acceptable loss.","29|I used those words. I will not ask you to forget that.","2|Then why send the list?","29|Because you deserve to know who made the decision. Including me.","2|Leave it here. I will read it when I can.","29|There are no conditions attached."},
   {"2|You called for the damaged ship to withdraw. Before anyone asked.","29|They could no longer hold their position.","2|That would have been true of the miners, too.","29|Yes.","2|I keep expecting an explanation that makes it smaller.","29|I kept looking for one myself. There is not one.","2|Refusing the next order did not save the people already dead.","29|No. It saved the people named in the next order. That is all I can claim."},
   {"29|The families have the records. Chen confirmed receipt through three separate relays.","2|Some will want you brought before a tribunal.","29|I included my service number. I will answer them.","2|And until then?","29|I serve here. I do the work. I do not call that repayment.","2|Good. I cannot put a price on them, and I am tired of people trying.","29|Will you still take my calls on the combat channel?","2|If you have something useful to say. Start there."}
  },
  {
   {"39|Did you move the diagnostic file?","40|You wanted it on your terminal. The request was clear.","39|I had not made the request.","40|Not aloud. Is that the distinction?","39|Sometimes a thought is a rehearsal. Sometimes I decide against it.","40|Then I have been answering questions you did not ask.","39|We both have. Can we try knocking first?","40|I do not know how to knock. But I can wait for an answer."},
   {"40|During the engagement, your hand hurt. Mine did not. I could not tell which ship to protect.","39|The feedback bypassed the filter. I saw your firing solution as if I had chosen it.","40|You changed it.","39|There was a friendly hull crossing the line.","40|I would have changed it too.","39|I know. That is what frightens me. I did not give you the chance.","40|We need a way to warn each other without becoming each other.","39|A deliberate signal. Something the interface cannot mistake for an instruction."},
   {"39|The filter held. I knew you were in trouble because you told me.","40|There was a moment before you answered. I disliked it.","39|So did I. But I could choose how to help.","40|I have prepared a separation model. It is incomplete. It may always be incomplete.","39|Do you want me to stop working on it?","40|No. I want the possibility to remain ours.","39|Then we keep the model. And we keep the signal.","40|Two voices. Neither required to be an echo."}
  },
  {
   {"34|The comms team asked why we still reserve a fourth channel.","32|It was the evacuation frequency.","33|It was the frequency nobody answered.","32|Branka.","33|They will hear the recording eventually. I would rather they heard it from us.","34|The transports called. We were ordered to hold position. We held.","32|I gave that order.","33|Then let us stop calling it a communications failure."},
   {"32|At the listening post, you moved before I authorised it.","33|The transports were taking fire.","32|I know why you moved. I want to know why you thought you had to hide it.","34|Because last time, asking again cost us another minute.","32|I believed breaking formation would lose the whole fleet.","33|Perhaps it would have. You still needed to hear us.","32|I heard the objections. I treated them as a failure of discipline.","34|We stayed with you afterwards. That does not mean the order was right."},
   {"32|I have rewritten our standing orders. Any captain can call for a rescue review.","33|Even while you are giving another order?","32|Especially then. A challenge goes on the command channel, not in a private apology afterwards.","34|And if we still disagree?","32|I remain responsible for the decision. I will state what I am risking, and why.","33|I can serve under that. I cannot promise to be polite.","34|She has never made that promise, Admiral.","32|No. I mistook the absence of one for disloyalty. I will try not to again."}
  }
 };
 public static final String[][][] CHOICES={
  {{"Ask whether the families know","Leave Mateo time with the records"},{"Ask what changed Rehn's mind","Keep the discussion on the people still alive"},{"Support an independent hearing","Let the families decide how to proceed"}},
  {{"Ask them to establish an explicit consent signal","Give them privacy to work it out"},{"Offer the fleet's technical support","Let them design their own safeguards"},{"Preserve the option of separation","Support their connection on their terms"}},
  {{"Ask for the complete account","Let the veterans speak privately"},{"Ask Harker to record the objections too","Ask what they need to change now"},{"Endorse a formal right to challenge orders","Let the three captains write their own protocol"}}
 };
 public static final String[][][] ANSWERS={
  {{"29|The families have been offered the records. Receiving them is their choice.","2|Thank you. I would rather not have an audience for this part."},{"29|I recognised a name on the next list. I wish I could claim it took more than that.","2|Then we agree on the next job. We can work from there."},{"29|I will preserve the originals for a hearing. No company counsel gets to edit them.","2|They have had enough decisions made for them. We will ask."}},
  {{"40|A request, then an answer. Silence will not count as permission.","39|We will call you if we need a third opinion. One we can actually finish giving."},{"39|An isolated test rig would help. No live connection without both of us agreeing.","40|Then we will bring you the result, rather than ask you to decide who we are."},{"40|Keep the model available. An exit is not the same thing as a demand to leave.","39|On our terms. That is the part the station never allowed."}},
  {{"34|I kept the recording. All of it. Including the calls we did not answer.","33|We will finish this. No more changing the subject to spare one another."},{"32|The objections belong in the record beside my order. Not in an appendix.","33|The right to say stop, and the certainty that someone will listen."},{"32|Then it applies to me first. Put my name on the order.","34|We will bring you something all three of us can sign. That may take a while."}}
 };
 /** A later scene acknowledges the player's previous response without forcing reconciliation. */
 static String[] lines(int arc,int scene){
  String[] base=SCENES[arc][scene];if(scene==0)return base;
  int choice=CaptainConversations.get().choices[arc][scene-1];if(choice<0)return base;
  String[][][] callbacks={
   {{"29|The families were offered the records, as you asked. No reply is being treated as an obligation.","2|I read the list. Thank you for giving me time."},{"29|You asked what changed my mind. I have been thinking about how little it took, and how long I waited.","2|We agreed to look after the people still alive. I saw you act on that."}},
   {{"40|We have been practising the consent signal. I am learning not to answer silence.","39|We used the privacy you gave us to work on a signal. It is imperfect, but it is ours."},{"39|The isolated tests you offered helped us find where the filter was failing.","40|We designed the safeguards ourselves. Now we can tell you what they actually protect."}},
   {{"34|The full recording is in your files. Including the objections. We have all heard it again.","33|We finished the discussion you left us to have. It was overdue."},{"32|The record now includes the objections beside the order, as you requested.","33|You asked what needed to change. We have something concrete to show you."}}
  };
  String[] out=new String[base.length+1];out[0]=callbacks[arc][scene-1][choice];System.arraycopy(base,0,out,1,base.length);return out;
 }
}
