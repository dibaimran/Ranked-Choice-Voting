import java.util.Arrays;
import java.util.List;
import java.util.*;

//Diba Imran
//CMCS375

//Please disregard all the print statements. It was used to track the logical bugs and fix

/**
 * An Election consists of the candidates running for office, the ballots that 
 * have been cast, and the total number of voters.  This class implements the 
 * ranked choice voting algorithm.
 * 
 * Ranked choice voting uses this process:
 * 
 * Rather than vote for a single candidate, a voter ranks all the 
 * candidates.  For example, if 3 candidates are running on the ballot, a voter
 * identifies their first choice, second choice, and third choice.
 * 
 * The first-choice votes are tallied.  If any candidate receives > 50% 
 * of the votes, that candidate wins.
 * 
 * If no candidate wins > 50% of the votes, the candidate(s) with the 
 * lowest number of votes is(are) eliminated.  For each ballot in which an
 * eliminated candidate is the first choice, the 2nd ranked candidate is now
 * the top choice for that ballot.

 * Steps 2 & 3 are repeated until a candidate wins, or all remaining 
 * candidates have exactly the same number of votes.  In the case of a tie, 
 * there would be a separate election involving just the tied candidates.
 * 
 */
public class Election {
    // All candidates that were in the election initially.  If a candidate is 
    // eliminated, they will still stay in this array.
    private final Candidate[] candidates;
    
    // The next slot in the candidates array to fill.
    private int nextCandidate;
    
    /**
     * Create a new Election object.  Initially, there are no candidates or 
     * votes.
     * @param numCandidates the number of candidates in the election.
     */
    public Election (int numCandidates) {
        this.candidates = new Candidate[numCandidates];
    }
    
    /**
     * Adds a candidate to the election
     * @param name the candidate's name
     */
    public void addCandidate (String name) {
        candidates[nextCandidate] = new Candidate (name);
        nextCandidate++;
    }
    
    /**
     * Adds a completed ballot to the election.
     * @param ranks A correctly formulated ballot will have exactly 1 
     * entry with a rank of 1, exactly one entry with a rank of 2, etc.  If 
     * there are n candidates on the ballot, the values in the rank array 
     * passed to the constructor will be some permutation of the numbers 1 to 
     * n.
     * @throws IllegalArgumentException if the ballot is not valid.
     */
    public void addBallot (int[] ranks) {
        if (!isBallotValid(ranks)) {
            throw new IllegalArgumentException("Invalid ballot");
        }
        Ballot newBallot = new Ballot(ranks);
        assignBallotToCandidate(newBallot);
    }

    /**
     * Checks that the ballot is the right length and contains a permutation 
     * of the numbers 1 to n, where n is the number of candidates.
     * @param ranks the ballot to check
     * @return true if the ballot is valid.
     */
    private boolean isBallotValid(int[] ranks) {
        if (ranks.length != candidates.length) {
            return false;
        }
        int[] sortedRanks = Arrays.copyOf(ranks, ranks.length);
        Arrays.sort(sortedRanks);
        for (int i = 0; i < sortedRanks.length; i++) {
            if (sortedRanks[i] != i + 1) {
                return false;
            }
        }
        return true;
    }

    /**
     * Determines which candidate is the top choice on the ballot and gives the
     * ballot to that candidate.
     * @param newBallot a ballot that is not currently assigned to a candidate
     */


    private void assignBallotToCandidate(Ballot newBallot) {

            int candidate = newBallot.getTopCandidate();
            

            //check if the candidate is eliminated
            //If eliminated, remove them from the list of candidates

            while(candidates[candidate].isEliminated() && candidate <= candidates.length){
                //System.out.println("Eliminated candidates to be removed and ballots Reassigned: "+candidates[candidate].getName());
                //if candidate is already eliminated, eliminate them from ballot as well 
                newBallot.eliminateCandidate(candidate);
                //System.out.println("candidate who should be removed from ballot: "+candidates[candidate].getName());

                 //find the new candidate who will get the vote
                candidate = newBallot.getTopCandidate();
                //System.out.println("New top candidate"+candidates[candidate].getName());
                //System.out.println("is"+candidates[candidate].getName()+"removed? "+candidates[candidate].isEliminated());
               
            }

            if(candidate < candidates.length){
             candidates[candidate].addBallot(newBallot);  
             //System.out.println("Ballot will be assigned to: " + candidates[candidate].getName()); 
            }

                
      
    }

    
    /**
     * Apply the ranked choice voting algorithm to identify the winner.
     * @return If there is a winner, this method returns a list containing just
     * the winner's name is returned.  If there is a tie, this method returns a
     * list containing the names of the tied candidates.
     */

    public List<String> selectWinner () {
        List<String> winners = new ArrayList<>();
        List<Candidate> eliminated;

        //we keep track of the remaining candidates in the list
        //if it becomes empty, we return the last set of eliminatedCandidates as tie
        List<Candidate> remaining = new ArrayList<Candidate>();

        //create a while loop until there is winner
        //to-do!!
        
        int votes = 0;
        for(int i=0; i<candidates.length;i++){
            votes += candidates[i].getVotes();
            remaining.add(candidates[i]);
        }

        int threshold = (votes+1)/2;

        List<Ballot> votes_notcounted = new ArrayList<Ballot>();

        

        while(!remaining.isEmpty()){

            // checks if anyone has more than the 50%

            for(int i=0; i<candidates.length;i++){
               if(!candidates[i].isEliminated() && candidates[i].getVotes() > threshold){
                winners.add(candidates[i].getName());
               }
            }
            if(!winners.isEmpty()){
                break;
            }   

        //Algorithm: step2: eliminate the candidates with the lowest votes

            //if anyone has 0 z votes, we just remove them from the game

            for(Candidate c: candidates){
                if(c.getVotes()==0){
                    remaining.remove(c);
                    votes_notcounted = c.eliminate();
                }
            }





            eliminated = eliminateLowest(remaining);

            //update the list of remaining candidates by removing the list of eliminated from it
            for(Candidate c: eliminated){
               // System.out.println("Candidates eliminated from remaining: "+ c.getName());
                remaining.remove(c);
            } 

            if(eliminated.size()==candidates.length || remaining.isEmpty()){
                for (int i=0; i<eliminated.size();i++){
                 winners.add(eliminated.get(i).getName());
                    }
                return winners;
            }

           

            if(remaining.size()==1){
                winners.add(remaining.get(0).getName());
                break;
            }

            //after elimination, we check if there is a tie
            //if true: we return the list of those who tied. Else we continue in the loop

            if(tie(remaining)){
                //change the remaining to a string list and return it

                for(Candidate c: remaining){
                   //System.out.println("Remaining final candidates after tie: "+ c.getName());
                    winners.add(c.getName());
                }

                break;
            } 




        }
         
        return winners;      

    }


    public boolean tie(List<Candidate> candidatess){

        int first = candidatess.get(0).getVotes();
        for(int i=1; i<candidatess.size();i++){
            if(candidatess.get(i).getVotes() != first){
                return false;
            }
            
        }

        //System.out.println("Is there a tie:" + tie);
        return true;
    }
    
    //eliminates the candidate with the lowest number of votes and retuns the list of eliminated candidates


    //New chance: check if you can insert an argument for eliminate instead of just calling it again and again
    public List<Candidate> eliminateLowest(List<Candidate> candidate_list){
        //count the total number of votes
        List <Candidate> eliminated_candidates = new ArrayList<Candidate>();

        //list of ballots for reassignment
        List<Ballot> ballots_toReassign = new ArrayList<Ballot>();


        int votes = 0;
        for(int i=0; i<candidates.length;i++){
            votes += candidates[i].getVotes();
           //System.out.println("votes:"+ candidates[i].getName() + ":"+candidates[i].getVotes());
        }

        //find the lowest vote 
        int lowest_vote = votes;

        for(int i=0; i < candidate_list.size() ; i++){
           if(candidate_list.get(i).getVotes() < lowest_vote){
                lowest_vote = candidate_list.get(i).getVotes();
            }   
        }  
        //System.out.println("Lowest vote: "+ lowest_vote); 

        //find the list of candidates with the lowest votes from the game 
        // we wanna make sure the reassignment of votes dont go for eliminated candidates
        // so we keep a list of eliminated candidates

        for(int i=0; i < candidate_list.size(); i++){
            if (candidate_list.get(i).getVotes() <= lowest_vote){
               //System.out.println("Candidate to be eliminated: "+candidate_list.get(i).getName());
                eliminated_candidates.add(candidate_list.get(i));
                List<Ballot> temp = candidate_list.get(i).eliminate();
                for(int j=0; j < temp.size(); j++){
                 ballots_toReassign.add(temp.get(j));   
                }
                

            }
        }

        //System.out.println("size of candidates after elimination: " + candidate_list.size());
        if(eliminated_candidates.size() == candidate_list.size()){

            return eliminated_candidates;
        }

        
        //reassign the ballots to the rest of candidates
        //for(int i=0; i < eliminated_candidates.size(); i++){
            //System.out.println("Reassign the votes for: "+ eliminated_candidates.get(i).getName());
            //we get the votes of the eliminated candidate and reassign it
             //ballots_toReassign = eliminated_candidates.get(i).eliminate();
            for(int j=0; j< ballots_toReassign.size(); j++){
                assignBallotToCandidate(ballots_toReassign.get(j));   

            }
       // }
        

        return eliminated_candidates;

    }


}
