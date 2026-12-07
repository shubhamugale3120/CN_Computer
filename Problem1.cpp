#include<iostream>
#include<string>

using namespace std;

int main(){
    string data;

    cout<<"Enter binary data: ";
    cin>>data;

    // Validate input
    int ami = 1,diff = 1,nrzi = -1;

    for(char bit : data ){
        if(bit != '0' && bit != '1'){
            cout<<"Invalid input. Please enter binary data only."<<endl;
            return 1;
        }
    }

    // Unipolar encoding
    cout<<"Unipolar encoding: ";
    for(char bit : data){
        if(bit == '1'){
            cout<<"1 ";
        }else{
            cout<<"0 ";
        }
    }

    //Polar encoding
    cout<<"\nPolar encoding: ";
    for(char bit : data){
        if(bit == '1'){
            cout<<"1 ";
        }else{
            cout<<"-1 ";
        }
    }

    //NRZ Inverted encoding
    cout<<"\nNRZ Inverted encoding: ";
    for(char bit : data){
        if(bit == '1'){
            
            nrzi = -nrzi;
        }
        cout<<nrzi<<" ";
    }

    // bipolar encoding
    cout<<"\nBipolar encoding: ";
    for(char bit : data){
        if(bit == '1'){
            cout<<ami<<" ";
            ami = -ami;
        }else{
            cout<<"0 ";
        }
    }

    //manchester encoding
    cout<<"\nManchester encoding: ";
    for(char bit : data){
        if(bit == '1'){
            cout<<"10 ";
        }else{
            cout<<"01 ";
        }
    }

    // Differential Manchester encoding
    cout<<"\nDifferential Manchester encoding: ";
    for(char bit : data){
        if(bit == '0'){
            diff = -diff;
        }
        cout<<diff<<" ";

        diff = -diff;

        cout<<diff<<" ";
        
    }

    cout<<endl;
    return 0;
}