#include<iostream>
#include<algorithm>
#include<vector>
using namespace std;

int main(){
    int n,w,lost;

    cout<<"Enter no of packets sent: ";
    cin>>n;

    cout<<"Enter window size: ";
    cin>>w;

    cout<<"Enter no of packets lost: ";
    cin>>lost;

    if(n <= 0 || w <= 0 || w > n || lost < 0 || lost > n){
        
        cout<<"Invalid input"<<endl;
        return 0;
    }

    vector<bool> received(n+1,false);

    int base = 1;

    bool lossSimulated = false;

    cout<<"\nSimulating packet transmission...\n";  

    while(base <=n){
        int end = min(base + w - 1, n);

        cout<<"\nSending packets from "<<base<<" to "<<end<<endl;

        for(int i = base; i <=end; i++){
            if(received[i]){
                cout<<"Packet "<<i<<" already received, skipping...\n";
                continue;
            }

            cout<<"Packet "<<i<<" sent successfully.\n";

            if(i == lost && !lossSimulated){
                cout<<"Packet "<<i<<" lost during transmission.\n";
                lossSimulated = true;
                continue;
            } 
            received[i] = true;

            cout<<"Acknowledgment for packet "<<i<<" received.\n";

            if(i !=base){
                cout<<"Frame"<<i<<"buffered(out of order)\n";
            }
            
        }

        for(int i = base; i <= end; i++){
            if(!received[i]){
                cout<<"\nTImeout for Frame "<<i<<". Retransmitting...\n";

                received[i] = true;

                cout<<"Receiver sends acknowledgment for Frame "<<i<<endl;
            }
        }

        while(base <= n && received[base]){
            cout<<"Frame "<<base<<" acknowledged, sliding window...\n";
            base++;
        }

        cout<<"Window slides forward.\n";
    }

    cout<<"\nAll Frames transmitted successfully.\n";

    return 0;
}