#include <iostream>
using namespace std;

int main()
{
    int a[10], b[10], c1, c2, c3;
    cout << "\nEnter the 4 bits of data: ";
    cin >> a[3] >> a[5] >> a[6] >> a[7];
    a[1] = a[3] ^ a[5] ^ a[7];
    a[2] = a[3] ^ a[6] ^ a[7];
    a[4] = a[5] ^ a[6] ^ a[7];

    cout << "\nThe 7 bits of data are: ";
    for (int i = 1; i <= 7; i++)
        cout << a[i] << " ";

    // Receiving the data
    cout << "\n\nEnter the received 7 bits of data: ";
    for (int i = 1; i <= 7; i++)
        cin >> b[i];
    c1 = b[1] ^ b[3] ^ b[5] ^ b[7];
    c2 = b[2] ^ b[3] ^ b[6] ^ b[7];
    c3 = b[4] ^ b[5] ^ b[6] ^ b[7];

    int p = c1 * 1 + c2 * 2 + c3 * 4;
    if (p == 0)
        cout << "\nNo error in received data";
    else
    {
        cout << "\nError at position: " << p;

        b[p] = b[p] ^ 1;

        cout << "\nCorrected data: ";

        for (int i = 1; i <= 7; i++)
            cout << b[i] << " ";
    }
}