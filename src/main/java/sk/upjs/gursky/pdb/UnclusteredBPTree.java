package sk.upjs.gursky.pdb;

import sk.upjs.gursky.bplustree.BPTree;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UnclusteredBPTree extends BPTree<PersonStringKey, SurnameAndOffsetEntry> {
    public static final int PAGE_SIZE = 4096;

    public UnclusteredBPTree(File indexFile) {
        super(SurnameAndOffsetEntry.class, indexFile);
    }

    public static UnclusteredBPTree newTreeBulkLoading(File indexFile) throws IOException, ClassNotFoundException {
//        var tree = new ClusteredBPTree(indexFile);
//        tree.openNewFile();
        File dataFile = new File("person.tab");
        RandomAccessFile raf = new RandomAccessFile(dataFile, "r");
        FileChannel channel = raf.getChannel();
        ByteBuffer buffer = ByteBuffer.allocateDirect(PAGE_SIZE);

        List<SurnameAndOffsetEntry> values = new ArrayList<>();

        for (int offset = 0; offset < raf.length(); offset += PAGE_SIZE) {
            buffer.clear(); // previniem pasku a zmazem ju
            channel.position(offset); // presuniem sa na disku na zaciatok stranky
            channel.read(buffer); // nacitam stranku do buffra
            buffer.rewind(); // previniem pasku/buffer na zaciatok
            int personCount = buffer.getInt();
            for (int i = 0; i < personCount; i++) {
                PersonEntry entry = new PersonEntry();
                entry.load(buffer);
                long entryOffset = offset + 4 + i * entry.getSize();
                values.add(new SurnameAndOffsetEntry(entry.surname,  entryOffset));
//                tree.add(entry);
            }
        }
        Collections.sort(values);
        var tree = new UnclusteredBPTree(indexFile);
        tree.openAndBatchUpdate(values.iterator(), values.size());
        return tree;
    }

    public List<PersonEntry> unclusteredIntervalQuery(PersonStringKey lower, PersonStringKey upper) throws IOException {
        List<SurnameAndOffsetEntry> surnameAndOffsetEntries = this.intervalQuery(lower, upper);
        List<PersonEntry> result = new ArrayList<>();


        File dataFile = new File("person.tab");

        try (RandomAccessFile raf = new RandomAccessFile(dataFile, "r")) {
        FileChannel channel = raf.getChannel();
        ByteBuffer buffer = ByteBuffer.allocateDirect(PAGE_SIZE);

        for (SurnameAndOffsetEntry entry : surnameAndOffsetEntries) {
            int localOffset = (int) (entry.offset % PAGE_SIZE);
            long pageOffset = entry.offset - localOffset;
            buffer.clear();
            channel.position(pageOffset);
            channel.read(buffer);
            buffer.position(localOffset);
            PersonEntry personEntry = new PersonEntry();
            personEntry.load(buffer);
            result.add(personEntry);

        }
        return result;

    } catch (IOException ex) {
            System.out.println(ex);
        }
        return result;
    }


}
