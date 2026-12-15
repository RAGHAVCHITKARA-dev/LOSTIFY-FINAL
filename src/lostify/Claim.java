package lostify;
public record Claim(String id,String itemId,String claimant,String proof,String status) {
    public void display(boolean admin) { System.out.println(id+" | Item: "+itemId+" | "+status+(admin?" | Student: "+claimant+" | Proof: "+proof:"")); }
}
